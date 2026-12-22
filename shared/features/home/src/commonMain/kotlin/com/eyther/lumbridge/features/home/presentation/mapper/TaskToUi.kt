package com.eyther.lumbridge.features.home.presentation.mapper

import com.eyther.lumbridge.features.home.presentation.model.HomePersonUi
import com.eyther.lumbridge.features.home.presentation.model.HomeTaskUi
import com.eyther.lumbridge.features.home.presentation.model.HomeTodayUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.presentation.mapper.toDateUi
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

private const val HOME_TASK_ROWS = 3

internal fun TaskDomain.toHomeUi(
    today: String,
    timeZone: String,
    members: List<MemberDomain> = emptyList(),
): HomeTaskUi =
    HomeTaskUi(
        id = id,
        title = title,
        date = toDateUi(today = LocalDate.parse(today), timeZone = timeZone),
        recurrence = recurrence,
        assignee = members.firstOrNull { it.id == assigneeId }?.let { member ->
            HomePersonUi(
                memberId = member.id,
                name = member.name,
                avatarPath = member.avatarPath,
            )
        },
    )

/** Splits open [tasks], soonest first, into what is due by today and a glance at tomorrow. */
internal fun homeTodayUi(
    tasks: List<TaskDomain>,
    today: String,
    timeZone: String,
    members: List<MemberDomain>,
): HomeTodayUi {
    val rows = tasks.map { it.toHomeUi(today = today, timeZone = timeZone, members = members) }
    val due = rows.filter { row -> row.date?.let { it.daysFromToday <= 0 } == true }
    val tomorrow = rows.filter { it.date?.daysFromToday == 1 }

    return HomeTodayUi(
        tasks = due.take(HOME_TASK_ROWS).toImmutableList(),
        dueCount = due.size,
        tomorrow = tomorrow.firstOrNull(),
        moreTomorrow = (tomorrow.size - 1).coerceAtLeast(0),
    )
}
