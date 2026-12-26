package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class DemoTaskDataSource(private val store: DemoHouseholdStore) : TaskDataSource {

    override fun stream() = store.tasks.map { AppResult.Success(it) }

    override suspend fun addTask(task: TaskDomain) = safeCall {
        store.tasks.update { it + task }
        Unit
    }

    override suspend fun completeTask(task: TaskDomain) = safeCall {
        store.tasks.update {
            it.map { row ->
                when {
                    row.id != task.id || row.dueAt != task.dueAt -> row
                    row.recurrence != TaskRecurrenceDomain.NONE && !row.completed -> {
                        row.copy(
                            dueAt = row.nextDue(
                                zone = store.context.timeZone,
                                today = today(store.context.timeZone),
                            ),
                            assigneeId = row.nextAssignee(store.members.map { it.id }.toSet())
                                ?: row.assigneeId,
                        )
                    }
                    else -> row.copy(completed = !row.completed)
                }
            }
        }
        Unit
    }

    override suspend fun completeTasks(tasks: List<TaskDomain>) =
        tasks.associate { it.id to completeTask(it) }

    override suspend fun removeTask(id: String) = safeCall {
        store.tasks.update { it.filterNot { row -> row.id == id } }
        Unit
    }

    override suspend fun removeTasks(ids: List<String>) = ids.associateWith { removeTask(it) }

    override suspend fun clearTasks(ids: List<String>) = ids.associateWith { id ->
        safeCall {
            store.tasks.update { it.filterNot { row -> row.id == id && row.canBeCleared } }
            if (store.tasks.value.any { it.id == id }) throw TaskError.Changed()
        }
    }

    override suspend fun updateTask(task: TaskDomain, previous: TaskDomain) = safeCall {
        store.tasks.update { rows -> rows.map { if (it.id == task.id) task else it } }
        Unit
    }
}
