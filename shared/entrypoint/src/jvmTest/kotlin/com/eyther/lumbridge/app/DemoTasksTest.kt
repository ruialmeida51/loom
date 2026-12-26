package com.eyther.lumbridge.app

import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.demo.data.DemoTaskDataSource
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.tasks.domain.errors.TaskError
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest

class DemoTasksTest {
    @Test
    fun clearingKeepsWhatWasReopenedAndWhatRepeats() = runTest {
        val store = DemoHouseholdStore(context = DemoHouseholdStore.households.first())
        store.tasks.value = listOf(
            chore(id = "done", completed = true),
            chore(id = "reopened", completed = false),
            chore(id = "repeats", completed = true).copy(recurrence = TaskRecurrenceDomain.DAILY),
        )
        val results = DemoTaskDataSource(store = store)
            .clearTasks(listOf("done", "reopened", "repeats", "gone"))
        assertEquals(listOf("reopened", "repeats"), store.tasks.value.map { it.id })
        assertIs<AppResult.Success<Unit>>(results["done"])
        assertIs<AppResult.Success<Unit>>(results["gone"])
        assertIs<TaskError.Changed>(assertIs<AppResult.Failure>(results["reopened"]).error)
        assertIs<TaskError.Changed>(assertIs<AppResult.Failure>(results["repeats"]).error)
    }

    private fun chore(id: String, completed: Boolean): TaskDomain =
        TaskDomain(
            id = id,
            title = id,
            dueAt = null,
            recurrence = TaskRecurrenceDomain.NONE,
            completed = completed,
        )
}
