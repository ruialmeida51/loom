package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.features.expenses.presentation.mapper.recentDayText
import kotlinx.datetime.LocalDate

/** The day a run of records was added. */
@Composable
internal fun HistoryDayTitle(day: LocalDate, today: LocalDate?, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier.semantics { heading() },
        text = recentDayText(day = day, today = today)
            ?: if (day.year == today?.year) weekdayDateText(day) else calendarDateText(day),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
