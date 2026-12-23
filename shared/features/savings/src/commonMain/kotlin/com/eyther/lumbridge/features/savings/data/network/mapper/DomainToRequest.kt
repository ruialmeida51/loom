package com.eyther.lumbridge.features.savings.data.network.mapper

import com.eyther.lumbridge.features.savings.data.network.model.request.AddSavingsEntryRequest
import com.eyther.lumbridge.features.savings.data.network.model.request.SaveSavingsGoalRequest
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsIconDomain

internal fun SavingsGoalDomain.toRequest(householdId: String): SaveSavingsGoalRequest =
    SaveSavingsGoalRequest(
        householdId = householdId,
        id = id,
        version = version,
        name = name,
        icon = when (icon) {
            SavingsIconDomain.TRIP -> "trip"
            SavingsIconDomain.HOME -> "home"
            SavingsIconDomain.GIFT -> "gift"
            SavingsIconDomain.SHOPPING -> "shopping"
            SavingsIconDomain.REPAIR -> "repair"
        },
        targetMinor = targetMinor,
        targetMonth = targetMonth?.toString(),
        remindMonthly = remindMonthly,
    )

internal fun SavingsEntryDomain.toRequest(
    householdId: String,
    monthly: Boolean,
): AddSavingsEntryRequest =
    AddSavingsEntryRequest(
        householdId = householdId,
        goalId = goalId,
        id = id,
        memberId = memberId,
        amountMinor = amountMinor,
        note = note,
        happenedOn = happenedOn.toString(),
        monthly = monthly,
    )
