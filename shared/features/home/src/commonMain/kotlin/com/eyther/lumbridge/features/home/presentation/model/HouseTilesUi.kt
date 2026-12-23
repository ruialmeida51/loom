package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable

/** What each tile in House says about its feature. Null parts have nothing to say yet. */
@Immutable
data class HouseTilesUi(
    val dinner: HouseDinnerUi? = null,
    val savings: HouseSavingsUi? = null,
    val birthday: HouseBirthdayUi? = null,
)
