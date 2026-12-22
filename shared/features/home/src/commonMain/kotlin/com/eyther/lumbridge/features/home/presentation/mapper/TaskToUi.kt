package com.eyther.lumbridge.features.home.presentation.mapper

import com.eyther.lumbridge.features.home.presentation.model.HomePersonUi
import com.eyther.lumbridge.features.home.presentation.model.HomeTaskUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.presentation.mapper.toDateUi
import kotlinx.datetime.LocalDate

internal fun TaskDomain.toHomeUi(
    today: String,
    timeZone: String,
    members: List<MemberDomain> = emptyList(),
): HomeTaskUi =
    HomeTaskUi(
        id = id,
        title = title,
        date = toDateUi(today = LocalDate.parse(today), timeZone = timeZone),
        assignee = members.firstOrNull { it.id == assigneeId }?.let { member ->
            HomePersonUi(
                memberId = member.id,
                name = member.name,
                avatarPath = member.avatarPath,
            )
        },
    )
