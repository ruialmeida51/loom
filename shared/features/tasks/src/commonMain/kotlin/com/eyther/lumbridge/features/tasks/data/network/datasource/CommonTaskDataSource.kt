package com.eyther.lumbridge.features.tasks.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.data.network.selectHouseholdRows
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.tasks.data.network.mapper.isDuplicateTask
import com.eyther.lumbridge.features.tasks.data.network.mapper.toDomain
import com.eyther.lumbridge.features.tasks.data.network.mapper.toRequest
import com.eyther.lumbridge.features.tasks.data.network.mapper.toTaskError
import com.eyther.lumbridge.features.tasks.data.network.mapper.toUpdateRequest
import com.eyther.lumbridge.features.tasks.data.network.model.request.CompleteTaskRequest
import com.eyther.lumbridge.features.tasks.data.network.model.response.TaskResponse
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow

class CommonTaskDataSource(
    private val access: SupabaseAccess,
    private val context: HouseholdContextDomain,
) : TaskDataSource {
    // Versions of one chore that were sent and not answered yet. Any of them may be what the server
    // has, so finding one there is not somebody else's change.
    private var sentTasks: List<TaskDomain> = emptyList()

    override fun stream(): Flow<AppResult<List<TaskDomain>>> {
        return access
            .watch {
                access.selectHouseholdRows<TaskResponse>("tasks", context.id).map {
                    it.toDomain()
                }
            }
            .asApiResult(mapError = Exception::toTaskError, retryTransientFailures = true)
    }

    override suspend fun addTask(task: TaskDomain): AppResult<Unit> {
        return safeApiCall(
            mapError = Exception::toTaskError,
        ) {
            val request = task.toRequest(householdId = context.id, userId = context.userId)
            rememberSent(task)

            access.write { client ->
                try {
                    client.from("tasks").insert(request)
                } catch (error: PostgrestRestException) {
                    if (!error.isDuplicateTask()) throw error
                    // An earlier try did arrive: only what was corrected since is left to save.
                    client.saveChanges(task = task, expected = sentTasks)
                }
            }
            sentTasks = emptyList()
        }
    }

    override suspend fun completeTask(task: TaskDomain): AppResult<Unit> {
        return safeApiCall(
            mapError = Exception::toTaskError,
        ) {
            access.write { client -> client.toggleCompletion(task) }
        }
    }

    override suspend fun completeTasks(tasks: List<TaskDomain>): Map<String, AppResult<Unit>> =
        access
            .writeEach(items = tasks, mapError = Exception::toTaskError) { client, task ->
                client.toggleCompletion(task)
            }
            .mapKeys { (task, _) -> task.id }

    override suspend fun removeTask(id: String): AppResult<Unit> {
        return safeApiCall(
            mapError = Exception::toTaskError,
        ) {
            access.write { client -> client.deleteTask(id) }
        }
    }

    override suspend fun removeTasks(ids: List<String>): Map<String, AppResult<Unit>> =
        access.writeEach(items = ids, mapError = Exception::toTaskError) { client, id ->
            client.deleteTask(id)
        }

    override suspend fun clearTasks(ids: List<String>): Map<String, AppResult<Unit>> =
        access.writeEach(items = ids, mapError = Exception::toTaskError) { client, id ->
            client.clearTask(id)
        }

    override suspend fun updateTask(task: TaskDomain, previous: TaskDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toTaskError) {
            val expected = sentTasks.filter { it.id == task.id } + previous
            rememberSent(task)

            access.write { client ->
                client.saveChanges(task = task, expected = expected)
            }
            sentTasks = emptyList()
        }

    private fun rememberSent(task: TaskDomain) {
        sentTasks = sentTasks.filter { it.id == task.id } + task
    }

    /** Saves [task] only while the server still has one of [expected], or has it saved already. */
    private suspend fun SupabaseClient.saveChanges(task: TaskDomain, expected: List<TaskDomain>) {
        val stored = storedTask(id = task.id)
        // Only the answer to an earlier try was lost.
        if (stored == task) return
        if (stored == null || stored !in expected) throw TaskError.Changed()

        val saved = from("tasks")
            .update(task.toUpdateRequest()) {
                select()
                filter {
                    eq("id", task.id)
                    eq("household_id", context.id)
                    // What completing changes, in case somebody does since the read above.
                    exact("completed", stored.completed)
                    isStill(column = "due_at", value = stored.dueAt?.toString())
                    isStill(column = "assignee_id", value = stored.assigneeId)
                }
            }
            .decodeList<TaskResponse>()
        if (saved.isEmpty()) throw TaskError.Changed()
    }

    private suspend fun SupabaseClient.storedTask(id: String): TaskDomain? =
        from("tasks")
            .select {
                filter {
                    eq("id", id)
                    eq("household_id", context.id)
                }
            }
            .decodeSingleOrNull<TaskResponse>()
            ?.toDomain()

    private fun PostgrestFilterBuilder.isStill(column: String, value: String?) {
        if (value == null) exact(column, null) else eq(column, value)
    }

    private suspend fun SupabaseClient.toggleCompletion(task: TaskDomain) {
        val request = CompleteTaskRequest(
            taskId = task.id,
            completed = !task.completed,
            expectedDueAt = task.dueAt?.toString(),
        )

        val applied = postgrest.rpc("set_task_completed", request).decodeAs<Boolean>()
        if (!applied) throw TaskError.Changed()
    }

    private suspend fun SupabaseClient.deleteTask(id: String) {
        from("tasks").delete {
            filter {
                eq("id", id)
                eq("household_id", context.id)
            }
        }
    }

    /** Deletes the task only if it is still [TaskDomain.canBeCleared] on the server. */
    private suspend fun SupabaseClient.clearTask(id: String) {
        val cleared = from("tasks")
            .delete {
                select()
                filter {
                    eq("id", id)
                    eq("household_id", context.id)
                    exact("completed", true)
                    eq("recurrence", ONE_OFF)
                }
            }
            .decodeList<TaskResponse>()
        // One that is gone already, as when the answer to an earlier try was lost, is cleared too.
        if (cleared.isEmpty() && storedTask(id = id) != null) throw TaskError.Changed()
    }

    private companion object {
        const val ONE_OFF = "none"
    }
}
