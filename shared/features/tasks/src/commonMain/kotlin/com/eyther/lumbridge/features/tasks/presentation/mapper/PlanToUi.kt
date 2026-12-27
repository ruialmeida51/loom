package com.eyther.lumbridge.features.tasks.presentation.mapper

import com.eyther.lumbridge.core.presentation.components.calendar.calendarUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.model.PlanDatesUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanDayUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanGroupUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import com.eyther.lumbridge.features.tasks.presentation.model.PlanUi
import com.eyther.lumbridge.features.tasks.presentation.model.TaskRowUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/**
 * Lays open [chores] out from the selected day of [dates] on. They arrive soonest first. With a
 * [personId], a chore that goes round shows on the days it is that person's turn.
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
    val glances: List<PlanItemUi.Glance> = (dinners + bills).filter { it.isFor(personId) }

    return PlanUi(
        calendar = calendarUi(
            anchor = dates.anchor,
            expanded = dates.monthOpen,
            selected = dates.selected,
            today = dates.today,
            dots = (openChores + laterTurns + glances).dots(),
        ),
        overdue = openChores
            .filter { it.isBeforeToday() && it.day?.date != dates.selected }
            .toImmutableList(),
        days = planGroups(
            chores = openChores,
            laterTurns = laterTurns,
            glances = glances,
            dates = dates,
        ),
        anytime = openChores.filter { it.day == null }.toImmutableList(),
    )
}

/** The chosen day, and those after it that hold something to do or to pay. */
private fun planGroups(
    chores: List<PlanItemUi.Chore>,
    laterTurns: List<PlanItemUi.Repeat>,
    glances: List<PlanItemUi.Glance>,
    dates: PlanDatesUi,
): ImmutableList<PlanGroupUi> {
    val from = maxOf(dates.today, dates.selected)
    val comingChores = chores.filter { item -> item.day?.let { it.date >= from } == true }
    val comingBills = glances
        .filterIsInstance<PlanItemUi.Bill>()
        .filter { it.day.date >= from && dates.isAhead(date = it.day.date) }
        .distinctBy { it.billId }
    val laterDays = (comingChores.mapNotNull { it.day } + comingBills.map { it.day })
        .filter { it.date != dates.selected }
        .distinct()
        .sortedBy { it.date }
    val chosen = PlanGroupUi(
        day = PlanDayUi(
            date = dates.selected,
            daysFromToday = dates.today.daysUntil(dates.selected),
        ),
        glances = glances.filter { it.day.date == dates.selected }.toImmutableList(),
        // Later turns of a chore show only on the day that was asked for.
        chores = (chores + laterTurns)
            .filter { it.day?.date == dates.selected }
            .toImmutableList(),
    )
    val later = laterDays.map { day ->
        PlanGroupUi(
            day = day,
            glances = glances
                .filter { it.day == day && (it !is PlanItemUi.Bill || it in comingBills) }
                .toImmutableList(),
            chores = comingChores.filter { it.day == day }.toImmutableList(),
        )
    }
    return (listOf(chosen) + later).toImmutableList()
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

private fun List<PlanItemUi>.dots(): Map<LocalDate, Int> =
    filterNot { it.isDailyRepeat() }
        .mapNotNull { it.day?.date }
        .groupingBy { it }
        .eachCount()
