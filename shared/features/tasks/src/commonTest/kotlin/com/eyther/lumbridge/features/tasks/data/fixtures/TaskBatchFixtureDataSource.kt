package com.eyther.lumbridge.features.tasks.data.fixtures

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart

/** Several chores: what is in [failingIds] cannot be written,
 * what is in [changedIds] was changed by somebody else, and [gate] holds writes back. */
internal class TaskBatchFixtureDataSource(vararg tasks: TaskDomain) : TaskDataSource {
    val items = MutableStateFlow<AppResult<List<TaskDomain>>>(AppResult.Success(tasks.toList()))
    val removedIds = mutableListOf<String>()
    val clearedIds = mutableListOf<String>()
    val completedIds = mutableListOf<String>()
    var failingIds = emptySet<String>()
    var changedIds = emptySet<String>()
    var loads = 0
    val addedTasks = mutableListOf<TaskDomain>()
    val updatedTasks = mutableListOf<TaskDomain>()
    var writesFail = false
    var updateError: AppError? = null
    var gate: CompletableDeferred<Unit>? = null

    override fun stream() = items.onStart { loads++ }

    override suspend fun completeTask(task: TaskDomain): AppResult<Unit> {
        completedIds += task.id
        return answer(task.id)
    }

    override suspend fun completeTasks(tasks: List<TaskDomain>): Map<String, AppResult<Unit>> =
        tasks.associate { it.id to completeTask(it) }

    override suspend fun removeTask(id: String): AppResult<Unit> {
        removedIds += id
        return answer(id)
    }

    override suspend fun removeTasks(ids: List<String>): Map<String, AppResult<Unit>> =
        ids.associateWith { removeTask(it) }

    /** Only what was asked to be cleared; deleting by hand never lands here. */
    override suspend fun clearTasks(ids: List<String>): Map<String, AppResult<Unit>> {
        clearedIds += ids
        return removeTasks(ids)
    }

    override suspend fun addTask(task: TaskDomain): AppResult<Unit> {
        addedTasks += task
        return answer(task.id)
    }

    override suspend fun updateTask(task: TaskDomain, previous: TaskDomain): AppResult<Unit> {
        updatedTasks += task
        updateError?.let { return AppResult.Failure(it) }
        return answer(task.id)
    }

    private suspend fun answer(id: String): AppResult<Unit> {
        gate?.await()
        return when {
            writesFail || id in failingIds -> AppResult.Failure(CommonError.NoConnection())
            id in changedIds -> AppResult.Failure(TaskError.Changed())
            else -> AppResult.Success(Unit)
        }
    }
}

internal fun choreFixture(
    id: String,
    completed: Boolean = false,
    recurrence: TaskRecurrenceDomain = TaskRecurrenceDomain.NONE,
): TaskDomain =
    TaskDomain(
        id = id,
        title = id,
        dueAt = null,
        recurrence = recurrence,
        completed = completed,
    )
