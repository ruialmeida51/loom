package com.eyther.lumbridge.features.expenses.data.network.mapper

import com.eyther.lumbridge.features.expenses.data.network.model.response.AccountMonthSpendingResponse
import com.eyther.lumbridge.features.expenses.domain.model.MonthSpendingDomain

internal fun List<AccountMonthSpendingResponse>.toMonthSpending(): MonthSpendingDomain =
    MonthSpendingDomain(shares = associate { it.userId to it.shareMinor })
