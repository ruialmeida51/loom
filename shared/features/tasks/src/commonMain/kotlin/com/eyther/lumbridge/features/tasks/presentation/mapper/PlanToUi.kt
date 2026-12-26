package com.eyther.lumbridge.features.tasks.presentation.mapper

import com.eyther.lumbridge.core.presentation.components.calendar.calendarUi
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarMarkUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.model.PlanDatesUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanDayUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/**
 * Lays open [chores] out around the selected day of [dates]. They arrive soonest first. With a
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
    dates: PlanDatesUi,
): PlanUi {
    val openChores = chores
        .map { PlanItemUi.Chore(row = it) }
        .filter { it.isFor(personId) }
    val laterTurns = chores
        .flatMap {
            it.toRepeats(
                until = dates.loaded.endInclusive,
                zone = timeZone,
                today = dates.today,
                members = members,
                userId = userId,
            )
        }
        .filter { it.isFor(personId) }
    val dinnersAndBills: List<PlanItemUi.Glance> = (dinners + bills).filter { it.isFor(personId) }
    val everything = openChores + laterTurns + dinnersAndBills

    // Each thing once: a later turn only shows on its own day.
    val choresOnOtherDays = openChores
        .filter { it.day?.date != dates.selected }
        .sortedBy { it.day?.date }
    val comingChores = choresOnOtherDays.filter { it.day != null && !it.isBeforeToday() }
    val comingDinnersAndBills = dinnersAndBills
        .filter { dates.isAhead(date = it.day.date) }
        .onceByNextDate()
        .filter { it.day.date != dates.selected }

    return PlanUi(
        calendar = calendarUi(
            anchor = dates.anchor,
            expanded = dates.monthOpen,
            selected = dates.selected,
            today = dates.today,
            marks = everything.marks(),
        ),
        overdue = choresOnOtherDays.filter { it.isBeforeToday() }.toImmutableList(),
        onDay = everything.filter { it.day?.date == dates.selected }.toImmutableList(),
        comingUp = (comingChores + comingDinnersAndBills)
            .sortedBy { it.day?.date }
            .toImmutableList(),
        anytime = openChores.filter { it.day == null }.toImmutableList(),
    )
}

/** Each bill once, by the first of its dates; every dinner has just one. */
private fun List<PlanItemUi.Glance>.onceByNextDate(): List<PlanItemUi.Glance> =
    distinctBy { if (it is PlanItemUi.Bill) it.billId else it.key }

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
