package com.eyther.lumbridge.features.home.presentation.mapper

import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.home.presentation.model.HomeBillUi

internal fun RecurringExpenseDomain.toHomeUi(currency: String): HomeBillUi =
    HomeBillUi(
        title = title,
        amount = MoneyDomain(minorUnits = amountMinor, currency = currency).formattedMagnitude(),
        date = nextOn,
    )
