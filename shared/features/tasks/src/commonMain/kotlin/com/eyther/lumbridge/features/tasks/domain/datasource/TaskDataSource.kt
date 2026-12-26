package com.eyther.lumbridge.features.tasks.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import kotlinx.coroutines.flow.Flow

interface TaskDataSource {
    fun stream(): Flow<AppResult<List<TaskDomain>>>

    suspend fun addTask(task: TaskDomain): AppResult<Unit>

    suspend fun completeTask(task: TaskDomain): AppResult<Unit>

    /** Completes each of [tasks], all still open, as one batch, and says by id how each went. */
    suspend fun completeTasks(tasks: List<TaskDomain>): Map<String, AppResult<Unit>>

    suspend fun removeTask(id: String): AppResult<Unit>

    /** Deletes the tasks with these [ids] as one batch, and says by id how each went. */
    suspend fun removeTasks(ids: List<String>): Map<String, AppResult<Unit>>

    /**
     * Clears the finished tasks with these [ids] as one batch, and says by id how each went. One
     * that is not finished for good any more, because somebody reopened it, stays and fails.
     */
    suspend fun clearTasks(ids: List<String>): Map<String, AppResult<Unit>>

    /**
     * Saves an edited [task]: its title, due date, repeat, reminder and people. It fails when the
     * chore is not [previous] any more, so nobody undoes what someone else did meanwhile.
     */
    suspend fun updateTask(task: TaskDomain, previous: TaskDomain): AppResult<Unit>
}
