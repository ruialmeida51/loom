package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.core.presentation.resources.weekdayName
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

// Within a week a weekday is unmistakable; further away it needs its date.
private const val WEEKDAY_REACH = 6

/** The day something falls on, at the end of its row, in red once it is late. */
@Composable
internal fun PlanDayLabel(date: LocalDate, daysFromToday: Int) {
    val today = date.minus(DatePeriod(days = daysFromToday))
    Text(
        text = when (daysFromToday) {
            in 2..WEEKDAY_REACH -> weekdayName(date.dayOfWeek)
            in -1..1 -> taskRelativeDayText(daysFromToday)
            else -> calendarShortDateText(date = date, currentYear = today.year)
        },
        style = MaterialTheme.typography.labelMedium,
        color = if (daysFromToday < 0) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
}
