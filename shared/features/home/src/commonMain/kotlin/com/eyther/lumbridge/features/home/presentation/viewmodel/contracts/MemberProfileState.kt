package com.eyther.lumbridge.features.home.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.presentation.model.PayOptionsUi
import com.eyther.lumbridge.features.home.domain.model.MemberProfileDomain
import com.eyther.lumbridge.features.home.presentation.mapper.toHomeUi
import com.eyther.lumbridge.features.home.presentation.model.HomeTaskUi
import com.eyther.lumbridge.features.home.presentation.model.MemberSettlementUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/** [profile] is null while loading and once the member has left ([missing]). */
data class MemberProfileState(
    val userId: String,
    val currency: String,
    val today: String,
    val timeZone: String,
    val profile: MemberProfileDomain? = null,
    val missing: Boolean = false,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: TextResource? = null,
) {
    val settlements: ImmutableList<MemberSettlementUi> = profile
        ?.let { profile ->
            val names = profile.members.associate { it.id to it.name.ifBlank { null } }
            profile.settlements.map { settlement ->
                MemberSettlementUi(
                    fromName = names[settlement.from],
                    toName = names[settlement.to],
                    fromIsYou = settlement.from == userId,
                    toIsYou = settlement.to == userId,
                    amount = MoneyDomain(settlement.amountMinor, currency).formattedMagnitude(),
                )
            }
        }
        .orEmpty()
        .toImmutableList()

    // When you owe them on the everyday account PayPal opens with that amount filled in; otherwise
    // it opens their page.
    val payOptions: PayOptionsUi? = if (profile?.handles != null) {
        PayOptionsUi(
            recipientName = profile.member.name,
            handles = profile.handles,
            amount = profile.settlements
                .firstOrNull { it.from == userId && it.to == profile.member.id }
                ?.let { MoneyDomain(it.amountMinor, currency).inputText() },
            currency = currency,
            linkWithoutAmount = true,
        )
    } else {
        null
    }

    // Shown in place of "nothing added yet" when the details could not be read.
    val paymentError: TextResource? = profile?.handlesError?.toTextResource()

    val tasks: ImmutableList<HomeTaskUi> = profile
        ?.openTasks
        ?.map { it.toHomeUi(today = today, timeZone = timeZone) }
        ?.toImmutableList() ?: persistentListOf()
}
