package com.eyther.lumbridge.features.expenses.presentation.mapper

import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain

/** What each person pays when this split is equal, or null until there is an amount to split. */
internal fun ExpenseSplitSelectionDomain.equalShareText(
    amountMinor: Long?,
    currency: String,
): String? =
    if (
        amountMinor == null ||
            method != ExpenseSplitMethodDomain.EQUAL ||
            participants.isEmpty()
    ) {
        null
    } else {
        runCatching {
            ExpenseSplitDomain.equal(amountMinor, participants.toList()).values.minOrNull()
        }
            .getOrNull()
            ?.let { MoneyDomain(minorUnits = it, currency = currency).formatted() }
    }
