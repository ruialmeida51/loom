package com.eyther.lumbridge.features.home.presentation.mapper

import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import com.eyther.lumbridge.features.home.presentation.model.HousePersonStatusUi
import com.eyther.lumbridge.features.home.presentation.model.HousePersonUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/** Everyone living here, you first, with what stands between each of them and you. */
internal fun List<MemberDomain>.toHousePeople(
    settlements: List<SuggestedSettlementDomain>,
    userId: String,
    currency: String,
): ImmutableList<HousePersonUi> =
    filter { it.active }
        .sortedByDescending { it.id == userId }
        .map { member ->
            val owesYou = settlements.firstOrNull { it.from == member.id && it.to == userId }
            val youOwe = settlements.firstOrNull { it.from == userId && it.to == member.id }
            HousePersonUi(
                member = member,
                isCurrentUser = member.id == userId,
                status = when {
                    owesYou != null -> HousePersonStatusUi.OWES_YOU
                    youOwe != null -> HousePersonStatusUi.YOU_OWE
                    member.isOwner -> HousePersonStatusUi.OWNER
                    else -> HousePersonStatusUi.MEMBER
                },
                amount = (owesYou ?: youOwe)?.let { settlement ->
                    MoneyDomain(
                        minorUnits = settlement.amountMinor,
                        currency = currency,
                    )
                        .formattedMagnitude()
                },
            )
        }
        .toImmutableList()
