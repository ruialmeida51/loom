package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.recentDayText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import kotlinx.datetime.LocalDate

/** The day a run of records was added. */
@Composable
internal fun HistoryDayTitle(day: LocalDate, today: LocalDate?, modifier: Modifier = Modifier) {
    GroupHeading(
        modifier = modifier,
        text = recentDayText(day = day, today = today)
            ?: if (day.year == today?.year) weekdayDateText(day) else calendarDateText(day),
    )
}
