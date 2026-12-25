package com.eyther.lumbridge.features.tasks.domain.model

import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/**
 * @param assigneeId Whose job this is; null means anyone in the household.
 * @param rotation Who takes turns, in order. Completing an occurrence passes it to the next one.
 * @param repeatDay The day of the month a monthly or yearly task is meant for, so one on the 31st
 * returns to it after a shorter month.
 */
data class TaskDomain(
    val id: String,
    val title: String,
    val dueAt: Instant?,
    val recurrence: TaskRecurrenceDomain,
    val completed: Boolean,
    val notificationEnabled: Boolean = false,
    val assigneeId: String? = null,
    val rotation: List<String> = emptyList(),
    val repeatDay: Int? = null,
) {
    val takesTurns: Boolean = rotation.isNotEmpty()

    /** Whose turn comes after the current one, among [activeIds]; null without turns. */
    fun nextAssignee(activeIds: Set<String>): String? {
        if (!takesTurns) return null
        val start = rotation.indexOf(assigneeId)
        return (1..rotation.size)
            .map { offset -> rotation[(start + offset).mod(rotation.size)] }
            .firstOrNull { it in activeIds && it != assigneeId }
    }

    /** Turns need a repeating task and must include the person whose turn it is now. */
    fun hasValidPeople(): Boolean =
        !takesTurns ||
            (recurrence != TaskRecurrenceDomain.NONE &&
                assigneeId in rotation &&
                rotation.distinct().size == rotation.size &&
                rotation.size <= MAXIMUM_ROTATION)

    /** A repeat stays at the household's wall-clock time across daylight-saving changes. */
    fun nextDue(zone: String): Instant? {
        val timeZone = TimeZone.of(zone)
        val local = dueAt?.toLocalDateTime(timeZone) ?: return null
        val date = nextDate(local.date) ?: return null
        return LocalDateTime(date = date, time = local.time).toInstant(timeZone)
    }

    /**
     * The days this repeats on after the one it is due now, up to and including [until]. Turns go
     * round the people in [activeIds].
     */
    fun repeats(until: LocalDate, zone: String, activeIds: Set<String>): List<TaskRepeatDomain> {
        val due = dueAt?.toLocalDateTime(TimeZone.of(zone))?.date ?: return emptyList()
        val dates = generateSequence(nextDate(due)) { nextDate(it) }.takeWhile { it <= until }
        val turns = generateSequence(this) { it.withNextTurn(activeIds) }.drop(1)
        return dates
            .zip(turns) { date, turn ->
                TaskRepeatDomain(date = date, assigneeId = turn.assigneeId)
            }
            .toList()
    }

    private fun withNextTurn(activeIds: Set<String>): TaskDomain =
        copy(assigneeId = nextAssignee(activeIds) ?: assigneeId)

    private fun nextDate(date: LocalDate): LocalDate? {
        val period = recurrence.period ?: return null
        if (!recurrence.followsTheMonth) return date.plus(period)
        val month = LocalDate(year = date.year, month = date.month, day = 1).plus(period)
        // The remembered day only counts while the date still follows from it.
        val monthEnd = date.day == date.lastDayOfMonth()
        val day = if (monthEnd) maxOf(repeatDay ?: 0, date.day) else date.day
        return LocalDate(
            year = month.year,
            month = month.month,
            day = minOf(day, month.lastDayOfMonth()),
        )
    }

    private fun LocalDate.lastDayOfMonth(): Int =
        LocalDate(year = year, month = month, day = 1)
            .plus(DatePeriod(months = 1))
            .minus(DatePeriod(days = 1))
            .day

    companion object {
        const val MAXIMUM_ROTATION = 20

        /**
         * Everyone in [memberIds] takes turns, in that order, when [takesTurns] and someone is
         * assigned; otherwise no rotation.
         *
         * @param current Stays as it is while [memberIds] lacks the person whose turn it is,
         *   because they left or the members have not loaded: turns cannot be worked out then.
         */
        fun rotationFor(
            assigneeId: String?,
            takesTurns: Boolean,
            memberIds: List<String>,
            current: List<String> = emptyList(),
        ): List<String> =
            when {
                !takesTurns || assigneeId == null -> emptyList()
                assigneeId in current && assigneeId !in memberIds -> current
                else -> (memberIds + assigneeId).distinct()
            }
    }
}
