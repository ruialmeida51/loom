package com.eyther.lumbridge.features.savings.data.network.mapper

import com.eyther.lumbridge.features.savings.data.network.model.response.SavingsEntryResponse
import com.eyther.lumbridge.features.savings.data.network.model.response.SavingsGoalResponse
import com.eyther.lumbridge.features.savings.data.network.model.response.SavingsScheduleResponse
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsIconDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsScheduleDomain
import kotlinx.datetime.LocalDate

internal fun SavingsGoalResponse.toDomain(
    entries: List<SavingsEntryDomain>,
    schedules: List<SavingsScheduleDomain>,
): SavingsGoalDomain =
    SavingsGoalDomain(
        id = id,
        name = name,
        icon = when (icon) {
            "home" -> SavingsIconDomain.HOME
            "gift" -> SavingsIconDomain.GIFT
            "shopping" -> SavingsIconDomain.SHOPPING
            "repair" -> SavingsIconDomain.REPAIR
            else -> SavingsIconDomain.TRIP
        },
        targetMinor = targetMinor,
        targetMonth = targetMonth?.let(LocalDate::parse),
        remindMonthly = remindMonthly,
        entries = entries,
        schedules = schedules,
        version = version,
    )

internal fun SavingsEntryResponse.toDomain(): SavingsEntryDomain =
    SavingsEntryDomain(
        id = id,
        goalId = goalId,
        memberId = memberId,
        amountMinor = amountMinor,
        note = note,
        happenedOn = LocalDate.parse(happenedOn),
    )

internal fun SavingsScheduleResponse.toDomain(): SavingsScheduleDomain =
    SavingsScheduleDomain(
        goalId = goalId,
        memberId = memberId,
        amountMinor = amountMinor,
        nextOn = LocalDate.parse(nextOn),
    )
