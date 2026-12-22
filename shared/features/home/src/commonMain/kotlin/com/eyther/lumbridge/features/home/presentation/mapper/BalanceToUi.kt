package com.eyther.lumbridge.features.home.presentation.mapper

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.expenses.domain.model.HouseholdLedgerDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceStatusUi
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceUi
import kotlinx.collections.immutable.toImmutableList

/** Summarises [balances] for [userId], naming the people they settle with. */
internal fun homeBalanceUi(
    balances: Map<String, Long>,
    userId: String,
    currency: String,
    memberNames: Map<String, String>,
): HomeBalanceUi {
    val own = balances[userId] ?: 0L
    val people = safeCall { HouseholdLedgerDomain.suggestions(balances) }
        .getOrNull()
        .orEmpty()
        .filter { it.from == userId || it.to == userId }
        .map { suggestion ->
            val other = if (suggestion.to == userId) suggestion.from else suggestion.to
            memberNames[other]?.ifBlank { null }
        }
        .toImmutableList()
    return HomeBalanceUi(
        status = when {
            own > 0 -> HomeBalanceStatusUi.OWED
            own < 0 -> HomeBalanceStatusUi.OWES
            else -> HomeBalanceStatusUi.SETTLED
        },
        amount = MoneyDomain(own, currency).formattedMagnitude(),
        people = people,
    )
}
