package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDate

/** @param time When the household is reminded; null when it is not. */
@Immutable
data class TaskDateUi(
    val daysFromToday: Int,
    val date: LocalDate,
    val time: String?,
)
