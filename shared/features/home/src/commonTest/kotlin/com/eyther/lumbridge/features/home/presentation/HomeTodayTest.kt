package com.eyther.lumbridge.features.home.presentation

import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeState
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class HomeTodayTest {

    @Test
    fun todayHoldsWhatIsDueByTonightAndGlancesAtTomorrow() {
        val today = state(
            task(id = "late", dueAt = "2026-12-20T10:00:00Z"),
            task(id = "today", dueAt = "2026-12-22T20:00:00Z"),
            task(id = "tomorrow", dueAt = "2026-12-23T08:00:00Z"),
            task(id = "tomorrow too", dueAt = "2026-12-23T09:00:00Z"),
            task(id = "next week", dueAt = "2026-12-29T09:00:00Z"),
            task(id = "any time", dueAt = null),
        )
            .todayTasks

        assertEquals(listOf("late", "today"), today.tasks.map { it.id })
        assertEquals(2, today.dueCount)
        assertEquals("tomorrow", today.tomorrow?.id)
        assertEquals(1, today.moreTomorrow)
    }

    @Test
    fun aBusyDayShowsThreeAndCountsTheRest() {
        val today = state(
            *Array(5) { index -> task(id = "$index", dueAt = "2026-12-22T1$index:00:00Z") },
        )
            .todayTasks

        assertEquals(3, today.tasks.size)
        assertEquals(5, today.dueCount)
        assertEquals(2, today.moreCount)
        assertNull(today.tomorrow)
    }

    private fun state(vararg tasks: TaskDomain) =
        HomeState(
            today = "2026-12-22",
            timeZone = "UTC",
            taskItems = tasks.toList(),
        )

    private fun task(id: String, dueAt: String?) =
        TaskDomain(
            id = id,
            title = id,
            dueAt = dueAt?.let(Instant::parse),
            recurrence = TaskRecurrenceDomain.NONE,
            completed = false,
        )
}
