package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable

/** @param percent Null for a goal without an amount. */
@Immutable
data class HouseSavingsUi(val name: String, val percent: Int?)
