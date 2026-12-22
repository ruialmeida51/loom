package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

/** Whether the user is owed, owes, or is settled on the household's everyday account. */
enum class HomeBalanceStatusUi {
    OWED,
    OWES,
    SETTLED,
}

/** @param people Who the user settles with; a null name means a former member. */
@Immutable
data class HomeBalanceUi(
    val status: HomeBalanceStatusUi,
    val amount: String,
    val people: ImmutableList<String?>,
)
