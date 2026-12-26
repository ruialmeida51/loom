package com.eyther.lumbridge.features.tasks.domain

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.domain.usecase.taskFromInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class TaskRepeatTest {
    private val zone = "Europe/Lisbon"

    @Test
    fun repeatDatesStopAtTheLastDayAsked() {
        val weekly = task(
            dueAt = "2026-12-22T09:00:00Z",
            repeatDay = null,
            recurrence = TaskRecurrenceDomain.WEEKLY,
        )
        assertEquals(
            listOf(LocalDate(2026, 12, 29), LocalDate(2027, 1, 5)),
            weekly
                .repeats(
                    until = LocalDate(2027, 1, 5),
                    zone = zone,
                    today = LocalDate(2026, 12, 22),
                    activeIds = emptySet(),
                )
                .map { it.date },
        )
    }

    @Test
    fun eachRepeatBelongsToWhoeverHasTheTurnByThen() {
        val shared = task(
            dueAt = "2026-12-22T09:00:00Z",
            repeatDay = null,
            recurrence = TaskRecurrenceDomain.WEEKLY,
        )
            .copy(assigneeId = "you", rotation = listOf("you", "left", "alex"))
        assertEquals(
            listOf("alex", "you"),
            shared
                .repeats(
                    until = LocalDate(2027, 1, 5),
                    zone = zone,
                    today = LocalDate(2026, 12, 22),
                    activeIds = setOf("you", "alex"),
                )
                .map { it.assigneeId },
        )
    }

    @Test
    fun aLateChoreComesBackAfterTodayWithTheTurnPassedOnce() {
        val late = task(
            dueAt = "2026-12-22T09:00:00Z",
            repeatDay = null,
            recurrence = TaskRecurrenceDomain.DAILY,
        )
            .copy(assigneeId = "you", rotation = listOf("you", "alex"))
        assertEquals(
            listOf(LocalDate(2026, 12, 28) to "alex", LocalDate(2026, 12, 29) to "you"),
            late
                .repeats(
                    until = LocalDate(2026, 12, 29),
                    zone = zone,
                    today = LocalDate(2026, 12, 27),
                    activeIds = setOf("you", "alex"),
                )
                .map { it.date to it.assigneeId },
        )
    }

    @Test
    fun aNewTimeInAShortMonthKeepsTheDayItIsMeantFor() {
        val february = task(dueAt = "2026-02-28T18:00:00Z", repeatDay = 31)
        val edited = taskFromInput(
            id = february.id,
            title = february.title,
            date = LocalDate(2026, 2, 28),
            time = LocalTime(hour = 9, minute = 0),
            recurrence = february.recurrence,
            notificationEnabled = false,
            assigneeId = null,
            takesTurns = false,
            memberIds = emptyList(),
            timeZone = zone,
            previous = february,
        )
        assertEquals(31, edited.getOrNull()?.repeatDay)
    }

    @Test
    fun aChoreDoneOnceDoesNotRepeat() {
        val once = task(
            dueAt = "2026-12-22T09:00:00Z",
            repeatDay = null,
            recurrence = TaskRecurrenceDomain.NONE,
        )
        assertNull(once.nextDue(zone = zone, today = LocalDate(2026, 12, 22)))
        assertEquals(
            emptyList(),
            once.repeats(
                until = LocalDate(2027, 1, 5),
                zone = zone,
                today = LocalDate(2026, 12, 22),
                activeIds = emptySet(),
            ),
        )
    }

    private fun task(
        dueAt: String,
        repeatDay: Int?,
        recurrence: TaskRecurrenceDomain = TaskRecurrenceDomain.MONTHLY,
    ) =
        TaskDomain(
            id = "filters",
            title = "Clean the filters",
            dueAt = Instant.parse(dueAt),
            recurrence = recurrence,
            completed = false,
            repeatDay = repeatDay,
        )
}
