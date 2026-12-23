package com.eyther.lumbridge.features.tasks.presentation.mapper

import com.eyther.lumbridge.core.presentation.components.calendar.calendarDates
import com.eyther.lumbridge.core.presentation.components.calendar.calendarUi
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarMarkUi
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.model.PlanDayUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/**
 * Lays open [chores] and [bills] out around the [selected] day. Both arrive soonest first. With
 * [onlyMine], a chore that goes round shows on the days it is this person's turn, and a bill shows
 * when they pay it.
 */
internal fun planUi(
    chores: List<TaskRowUi>,
    bills: List<RecurringExpenseDomain>,
    onlyMine: Boolean,
    members: List<MemberDomain>,
    userId: String,
    currency: String,
    timeZone: String,
    today: LocalDate,
    selected: LocalDate,
    anchor: LocalDate,
    monthOpen: Boolean,
): PlanUi {
    val horizon = maxOf(calendarDates(anchor = anchor, expanded = monthOpen).last(), selected)
    val open = chores
        .filter { !onlyMine || it.isMine }
        .map { PlanItemUi.Chore(row = it) }
    val repeats = chores
        .flatMap {
            it.toRepeats(
                until = horizon,
                zone = timeZone,
                today = today,
                members = members,
                userId = userId,
            )
        }
        .filter { !onlyMine || it.isMine }
    val shownBills = bills.filter { !onlyMine || it.paidBy == userId }
    val billDays = shownBills.flatMap { bill ->
        // The next one is always known, however far away it is.
        bill.datesUntil(maxOf(horizon, bill.nextOn)).map { date ->
            PlanItemUi.Bill(
                id = bill.id,
                title = bill.title,
                amount = MoneyDomain(bill.amountMinor, currency).formattedMagnitude(),
                payer = members.firstOrNull { it.id == bill.paidBy },
                paidByYou = bill.paidBy == userId,
                day = PlanDayUi(date = date, daysFromToday = today.daysUntil(date)),
            )
        }
    }
    val dated = (open + repeats + billDays).filter { it.day != null }
    // Each thing once: a repeat only shows on its own day.
    val otherDays = (open + billDays.distinctBy { it.id })
        .filter { it.day?.date != selected }
        .sortedBy { it.day?.date }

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
        .repeats(until = until, zone = zone, activeIds = members.map { it.id }.toSet())
        .filter { it.date > today }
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
