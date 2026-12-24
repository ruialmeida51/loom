package com.eyther.lumbridge.features.expenses.presentation.mapper

import com.eyther.lumbridge.features.expenses.domain.model.ExpenseStandingDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseStandingUi

internal fun ExpenseStandingDomain.toUi(currency: String): ExpenseStandingUi =
    when (this) {
        is ExpenseStandingDomain.Lent ->
            ExpenseStandingUi.Lent(
                amount = MoneyDomain(minorUnits = amountMinor, currency = currency).formatted(),
            )
        is ExpenseStandingDomain.Owes ->
            ExpenseStandingUi.Owes(
                amount = MoneyDomain(minorUnits = amountMinor, currency = currency).formatted(),
            )
        is ExpenseStandingDomain.OnlyTheirs -> ExpenseStandingUi.OnlyYours
        is ExpenseStandingDomain.NotInvolved -> ExpenseStandingUi.NotInvolved
    }
