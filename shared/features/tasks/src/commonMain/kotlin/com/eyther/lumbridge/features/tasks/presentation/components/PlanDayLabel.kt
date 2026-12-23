package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** The day something falls on, at the end of its row, in red once it is late. */
@Composable
internal fun PlanDayLabel(date: LocalDate, daysFromToday: Int) {
    val today = date.minus(DatePeriod(days = daysFromToday))
    Text(
        text = if (daysFromToday in -1..1) taskRelativeDayText(daysFromToday)
        else nearDayText(date = date, today = today),
        style = MaterialTheme.typography.labelMedium,
        color = if (daysFromToday < 0) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
}
