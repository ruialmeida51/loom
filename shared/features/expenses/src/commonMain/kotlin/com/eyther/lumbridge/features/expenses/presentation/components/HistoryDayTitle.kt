package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.history_today
import com.eyther.lumbridge.features.expenses.generated.resources.history_yesterday
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource

/** The day a run of records was added. */
@Composable
internal fun HistoryDayTitle(day: LocalDate, today: LocalDate?, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier.semantics { heading() },
        text = when {
            today == null || day.year != today.year -> calendarDateText(day)
            day == today -> stringResource(Res.string.history_today)
            day.daysUntil(today) == 1 -> stringResource(Res.string.history_yesterday)
            else -> weekdayDateText(day)
        },
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
