package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.date_days_ago
import com.eyther.lumbridge.features.tasks.generated.resources.date_in_days
import com.eyther.lumbridge.features.tasks.generated.resources.date_label
import com.eyther.lumbridge.features.tasks.generated.resources.date_label_without_time
import com.eyther.lumbridge.features.tasks.generated.resources.date_today
import com.eyther.lumbridge.features.tasks.generated.resources.date_tomorrow
import com.eyther.lumbridge.features.tasks.generated.resources.date_yesterday
import com.eyther.lumbridge.features.tasks.presentation.model.TaskDateUi
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TaskDueDate(date: TaskDateUi, modifier: Modifier = Modifier) {
    val relative = taskRelativeDayText(date.daysFromToday)
    val today = date.date.minus(DatePeriod(days = date.daysFromToday))
    val absolute = calendarShortDateText(date = date.date, currentYear = today.year)
    Text(
        modifier = modifier,
        text = if (date.time == null) {
            stringResource(Res.string.date_label_without_time, relative, absolute)
        } else {
            stringResource(Res.string.date_label, relative, absolute, date.time)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = if (date.daysFromToday < 0) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
}

/** The day a task is due, in words: today, tomorrow, yesterday or how far away it is. */
@Composable
fun taskRelativeDayText(daysFromToday: Int): String =
    when (daysFromToday) {
        0 -> stringResource(Res.string.date_today)
        1 -> stringResource(Res.string.date_tomorrow)
        -1 -> stringResource(Res.string.date_yesterday)
        else ->
            if (daysFromToday > 0)
                pluralStringResource(
                    Res.plurals.date_in_days,
                    daysFromToday,
                    daysFromToday,
                )
            else
                pluralStringResource(
                    Res.plurals.date_days_ago,
                    -daysFromToday,
                    -daysFromToday,
                )
    }
