package com.eyther.lumbridge.features.household.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import kotlinx.collections.immutable.ImmutableList

/** @param others Who else lives there; null while unknown. */
@Immutable
data class HouseholdChoiceUi(
    val household: HouseholdDomain,
    val others: ImmutableList<String>?,
)
