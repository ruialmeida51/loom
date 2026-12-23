package com.eyther.lumbridge.features.notes.presentation.mapper

import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun HouseActivityDomain.toUi(
    members: List<MemberDomain>,
    userId: String,
    timeZone: TimeZone,
    today: LocalDate,
): HouseActivityUi {
    val moment = happenedAt.toLocalDateTime(timeZone)
    return HouseActivityUi(
        activity = this,
        actor = members.firstOrNull { it.id == actorId },
        target = members.firstOrNull { it.id == targetId },
        actorIsUser = actorId == userId,
        targetIsUser = targetId == userId,
        happenedOn = moment.date,
        today = today,
        time = moment.hour.toString().padStart(2, '0') + ":" +
            moment.minute.toString().padStart(2, '0'),
    )
}
