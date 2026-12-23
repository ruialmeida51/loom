package com.eyther.lumbridge.features.household.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.model.HouseholdChoiceUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

data class HouseholdState(
    val userId: String,
    val items: List<HouseholdDomain> = emptyList(),
    val people: Map<String, List<MemberDomain>> = emptyMap(),
    val showChooser: Boolean = false,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: TextResource? = null,
) {

    val choices: ImmutableList<HouseholdChoiceUi> = items
        .map { household ->
            HouseholdChoiceUi(
                household = household,
                others = people[household.id]
                    ?.filter { it.active && it.id != userId }
                    ?.map { it.name }
                    ?.toImmutableList(),
            )
        }
        .toImmutableList()
    val isFirstHome: Boolean = !loading && items.isEmpty() && error == null
}
