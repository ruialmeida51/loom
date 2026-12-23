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
    fun aMonthlyChoreOnThe31stReturnsToItAfterAShortMonth() {
        val january = task(dueAt = "2026-01-31T09:00:00Z", repeatDay = 31)
        val february = january.copy(dueAt = january.nextDue(zone))
        assertEquals(Instant.parse("2026-02-28T09:00:00Z"), february.dueAt)
        assertEquals(Instant.parse("2026-03-31T08:00:00Z"), february.nextDue(zone))
    }

    @Test
    fun aDateMovedElsewhereWinsOverAStaleDay() {
        val moved = task(dueAt = "2026-04-10T09:00:00Z", repeatDay = 31)
        assertEquals(Instant.parse("2026-05-10T09:00:00Z"), moved.nextDue(zone))
    }

    @Test
    fun aYearlyChoreOnALeapDayHasSomewhereToGo() {
        val leap = task(
            dueAt = "2028-02-29T09:00:00Z",
            repeatDay = 29,
            recurrence = TaskRecurrenceDomain.YEARLY,
        )
        assertEquals(Instant.parse("2029-02-28T09:00:00Z"), leap.nextDue(zone))
    }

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
                .repeats(until = LocalDate(2027, 1, 5), zone = zone, activeIds = emptySet())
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
                    activeIds = setOf("you", "alex"),
                )
                .map { it.assigneeId },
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
        assertNull(once.nextDue(zone))
        assertEquals(
            emptyList(),
            once.repeats(until = LocalDate(2027, 1, 5), zone = zone, activeIds = emptySet()),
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
