package com.eyther.lumbridge.features.tasks.presentation.mapper

import com.eyther.lumbridge.core.presentation.components.calendar.calendarDates
import com.eyther.lumbridge.core.presentation.components.calendar.calendarUi
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarMarkUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.model.PlanDayUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

private const val DAYS_AHEAD = 7

/** Today and the seven days after it, which Coming up covers wherever the calendar ends. */
internal fun LocalDate.weekAhead(): ClosedRange<LocalDate> =
    this..plus(DatePeriod(days = DAYS_AHEAD))

/**
 * Lays open [chores] out around the [selected] day. They arrive soonest first. With a
 * [personId], a chore that goes round shows on the days it is that person's turn. [dinners] and
 * [bills] sit after the chores of their day.
 */
internal fun planUi(
    chores: List<TaskRowUi>,
    dinners: List<PlanItemUi.Dinner>,
    bills: List<PlanItemUi.Bill>,
    personId: String?,
    members: List<MemberDomain>,
    userId: String,
    timeZone: String,
    today: LocalDate,
    selected: LocalDate,
    anchor: LocalDate,
    monthOpen: Boolean,
): PlanUi {
    val shown = calendarDates(anchor = anchor, expanded = monthOpen)
    val open = chores
        .map { PlanItemUi.Chore(row = it) }
        .filter { it.isFor(personId) }
    val repeats = chores
        .flatMap {
            it.toRepeats(
                until = maxOf(shown.last(), selected),
                zone = timeZone,
                today = today,
                members = members,
                userId = userId,
            )
        }
        .filter { it.isFor(personId) }
    val others = (dinners + bills).filter { it.isFor(personId) }
    val dated = (open + repeats + others).filter { it.day != null }
    // Each thing once: a repeat only shows on its own day.
    val otherDays = open
        .filter { it.day?.date != selected }
        .sortedBy { it.day?.date }
    val weekAhead = today.weekAhead()
    val otherComing = others
        .filter { item -> item.day?.date?.let { it in shown || it in weekAhead } == true }
        .filterNot { it.isBeforeToday() }
        .distinctBy { if (it is PlanItemUi.Bill) it.billId else it.key }
        .filter { it.day?.date != selected }

    return PlanUi(
        calendar = calendarUi(
            anchor = anchor,
            expanded = monthOpen,
            selected = selected,
            today = today,
            marks = dated.marks(),
        ),
        overdue = otherDays.filter { it.isBeforeToday() }.toImmutableList(),
        onDay = dated.filter { it.day?.date == selected }.toImmutableList(),
        comingUp = otherDays
            .filter { it.day != null && !it.isBeforeToday() }
            .plus(otherComing)
            .sortedBy { it.day?.date }
            .toImmutableList(),
        anytime = open.filter { it.day == null }.toImmutableList(),
    )
}

/** The days a chore comes back on. Days already gone hold none: a late chore waits as one row. */
private fun TaskRowUi.toRepeats(
    until: LocalDate,
    zone: String,
    today: LocalDate,
    members: List<MemberDomain>,
    userId: String,
): List<PlanItemUi.Repeat> =
    task
        .repeats(
            until = until,
            zone = zone,
            today = today,
            activeIds = members.map { it.id }.toSet(),
        )
        .map { repeat ->
            val assignee = members.firstOrNull { it.id == repeat.assigneeId }
            PlanItemUi.Repeat(
                taskId = task.id,
                title = task.title,
                recurrence = task.recurrence,
                assignee = assignee,
                isMine = assignee?.id == userId,
                day = PlanDayUi(
                    date = repeat.date,
                    daysFromToday = today.daysUntil(repeat.date),
                ),
            )
        }

// A daily chore would only put a dot on every day.
private fun PlanItemUi.isDailyRepeat(): Boolean =
    this is PlanItemUi.Repeat && recurrence == TaskRecurrenceDomain.DAILY

private fun PlanItemUi.isBeforeToday(): Boolean = day?.let { it.daysFromToday < 0 } == true

private fun List<PlanItemUi>.marks(): Map<LocalDate, Set<CalendarMarkUi>> =
    filterNot { it.isDailyRepeat() }
        .mapNotNull { item -> item.day?.let { it.date to item.mark } }
        .groupBy(keySelector = { it.first }, valueTransform = { it.second })
        .mapValues { (_, marks) -> marks.toSet() }
