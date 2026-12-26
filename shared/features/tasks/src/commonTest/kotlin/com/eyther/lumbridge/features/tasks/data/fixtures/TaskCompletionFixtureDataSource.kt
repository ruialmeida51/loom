package com.eyther.lumbridge.features.tasks.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class TaskCompletionFixtureDataSource : TaskDataSource {
    val task =
        TaskDomain(
            "daily",
            "Take out recycling",
            Instant.parse("2026-11-16T18:00:00Z"),
            TaskRecurrenceDomain.DAILY,
            false,
        )
    val items = MutableStateFlow<AppResult<List<TaskDomain>>>(AppResult.Success(listOf(task)))

    /** What the next load finds, when it is not what is shown. */
    var stored: TaskDomain? = null
    val completion = CompletableDeferred<AppResult<Unit>>()
    var calls = 0
    var removalCalls = 0
    var removalGate: CompletableDeferred<AppResult<Unit>>? = null
    var removalResult: AppResult<Unit> = AppResult.Success(Unit)

    override fun stream(): Flow<AppResult<List<TaskDomain>>> =
        items.map { shown -> stored?.let { AppResult.Success(listOf(it)) } ?: shown }

    override suspend fun addTask(task: TaskDomain): AppResult<Unit> = AppResult.Success(Unit)

    override suspend fun completeTask(task: TaskDomain): AppResult<Unit> {
        calls++
        return completion.await()
    }

    override suspend fun removeTask(id: String): AppResult<Unit> {
        removalCalls++
        val result = removalGate?.await() ?: removalResult
        if (result is AppResult.Success) items.value = AppResult.Success(emptyList())
        return result
    }

    override suspend fun updateTask(task: TaskDomain, previous: TaskDomain): AppResult<Unit> =
        AppResult.Success(Unit)

    override suspend fun completeTasks(tasks: List<TaskDomain>): Map<String, AppResult<Unit>> =
        tasks.associate { it.id to completeTask(it) }

    override suspend fun removeTasks(ids: List<String>): Map<String, AppResult<Unit>> =
        ids.associateWith { removeTask(it) }

    override suspend fun clearTasks(ids: List<String>): Map<String, AppResult<Unit>> =
        removeTasks(ids)
}
