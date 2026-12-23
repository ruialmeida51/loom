package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDate

@Immutable
data class PlanDayUi(val date: LocalDate, val daysFromToday: Int)
