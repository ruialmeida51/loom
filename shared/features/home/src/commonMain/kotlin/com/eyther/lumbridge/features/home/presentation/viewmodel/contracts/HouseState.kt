package com.eyther.lumbridge.features.home.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.HouseholdLedgerDomain
import com.eyther.lumbridge.features.home.presentation.mapper.toHousePeople
import com.eyther.lumbridge.features.home.presentation.model.HousePersonUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList

/** @param balances Null until they load, or when they can't: the faces show without amounts. */
data class HouseState(
    val userId: String,
    val currency: String,
    val members: List<MemberDomain> = emptyList(),
    val balances: Map<String, Long>? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: TextResource? = null,
) {
    val people: ImmutableList<HousePersonUi> = members.toHousePeople(
        settlements = safeCall { HouseholdLedgerDomain.suggestions(balances.orEmpty()) }
            .getOrNull()
            .orEmpty(),
        userId = userId,
        currency = currency,
    )

    // Only owners can bring someone in.
    val canInvite: Boolean = members.any { it.id == userId && it.isOwner }
}
