package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

data class SavingsEntryFormState(
    val userId: String,
    val currency: String,
    val today: LocalDate,
    val takingOut: Boolean,
    val goal: SavingsGoalDomain? = null,
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val amount: String = "",
    val memberId: String = userId,
    val happenedOn: LocalDate = today,
    val monthly: Boolean = false,
    val note: String = "",
    val loading: Boolean = true,
    val busy: Boolean = false,
    val redirectTo: SavingsEntryFormScreenViewModelContract.RedirectTo? = null,
    val error: TextResource? = null,
) {
    val amountMinor: Long? = safeCall {
        MoneyDomain.parse(text = amount, currency = currency).minorUnits
    }
        .getOrNull()
    val signedMinor: Long? = amountMinor?.let { if (takingOut) -it else it }
    val savedAfterMinor: Long = (goal?.savedMinor ?: 0) + (signedMinor ?: 0)

    val people: ImmutableList<MemberDomain> = members.filter { it.active }.toImmutableList()

    // The usual round sums, and this person's part of the plan when there is one.
    val suggestions: ImmutableList<Long> = suggestedAmounts().toImmutableList()

    // Everyone sets their own, and one person has one per goal.
    val canRepeat: Boolean = !takingOut &&
        memberId == userId &&
        goal != null &&
        goal.schedules.none { it.memberId == userId }
    val canSave: Boolean = goal != null && !busy && amountMinor != null && amountMinor > 0

    private fun suggestedAmounts(): List<Long> {
        val monthly = goal?.monthlyMinor(today = today)
        val share = monthly?.let {
            SavingsGoalDomain.shareMinor(monthlyMinor = it, people = members.count { it.active })
        }
        return (ROUND_SUMS + listOfNotNull(if (takingOut) null else share)).distinct()
    }

    private companion object {
        val ROUND_SUMS = listOf(20_00L, 50_00L, 100_00L)
    }
}
