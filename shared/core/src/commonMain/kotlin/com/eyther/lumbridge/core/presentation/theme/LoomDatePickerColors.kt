package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Material's calendar with the chosen day in the same green as the app's main buttons. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun loomDatePickerColors(): DatePickerColors =
    DatePickerDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surface,
        selectedDayContainerColor = LoomColors.action,
        selectedDayContentColor = LoomColors.onAction,
        selectedYearContainerColor = LoomColors.action,
        selectedYearContentColor = LoomColors.onAction,
    )
