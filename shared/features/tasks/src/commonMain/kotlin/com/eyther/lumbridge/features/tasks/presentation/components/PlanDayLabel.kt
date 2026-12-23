package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** The day something falls on, at the end of its row. */
@Composable
internal fun PlanDayLabel(date: LocalDate, daysFromToday: Int) {
    Text(
        text = planDayText(date = date, daysFromToday = daysFromToday),
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The day in as few words as are clear: Tomorrow, Sunday or 22 January. */
@Composable
internal fun planDayText(date: LocalDate, daysFromToday: Int): String =
    if (daysFromToday in -1..1) taskRelativeDayText(daysFromToday)
    else nearDayText(date = date, today = date.minus(DatePeriod(days = daysFromToday)))
