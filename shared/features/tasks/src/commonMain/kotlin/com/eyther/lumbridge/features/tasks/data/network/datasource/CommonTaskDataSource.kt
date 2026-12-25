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
import com.eyther.lumbridge.features.tasks.data.network.model.request.AssignTaskRequest
import com.eyther.lumbridge.features.tasks.data.network.model.request.CompleteTaskRequest
import com.eyther.lumbridge.features.tasks.data.network.model.response.TaskResponse
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow

class CommonTaskDataSource(
    private val access: SupabaseAccess,
    private val context: HouseholdContextDomain,
) : TaskDataSource {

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

            access.write { client ->
                try {
                    client.from("tasks").insert(request)
                } catch (error: PostgrestRestException) {
                    if (!error.isDuplicateTask()) throw error
                    // An earlier try did arrive: only what was corrected since is left to save.
                    client.saveChanges(task)
                }
            }
            Unit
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

    override suspend fun assignTask(task: TaskDomain): AppResult<Unit> {
        return safeApiCall(
            mapError = Exception::toTaskError,
        ) {
            access.write { client ->
                client.from("tasks").update(
                    AssignTaskRequest(assigneeId = task.assigneeId, rotation = task.rotation),
                ) {
                    filter {
                        eq("id", task.id)
                        eq("household_id", context.id)
                    }
                }
            }
            Unit
        }
    }

    override suspend fun updateTask(task: TaskDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toTaskError) {
            access.write { client -> client.saveChanges(task) }
        }

    private suspend fun SupabaseClient.saveChanges(task: TaskDomain) {
        from("tasks").update(task.toUpdateRequest()) {
            filter {
                eq("id", task.id)
                eq("household_id", context.id)
            }
        }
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
}
