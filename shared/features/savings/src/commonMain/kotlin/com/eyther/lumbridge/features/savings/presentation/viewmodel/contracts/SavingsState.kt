package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

data class SavingsState(
    val currency: String,
    val today: LocalDate,
    val goals: ImmutableList<SavingsGoalDomain> = persistentListOf(),
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: TextResource? = null,
) {
    val goingOn: ImmutableList<SavingsGoalDomain> = goals.filterNot { it.reached }.toImmutableList()
    val reached: ImmutableList<SavingsGoalDomain> = goals.filter { it.reached }.toImmutableList()
    val peopleCount: Int = members.count { it.active }
}
