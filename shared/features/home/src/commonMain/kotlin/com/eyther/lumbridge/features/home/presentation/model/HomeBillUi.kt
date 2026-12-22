package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDate

@Immutable
data class HomeBillUi(
    val title: String,
    val amount: String,
    val date: LocalDate,
)
