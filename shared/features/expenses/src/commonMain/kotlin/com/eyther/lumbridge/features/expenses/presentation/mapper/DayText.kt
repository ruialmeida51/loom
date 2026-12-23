package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.history_today
import com.eyther.lumbridge.features.expenses.generated.resources.history_yesterday
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

/** A day as people say it: Today, Yesterday, or its date. */
@Composable
internal fun dayText(day: LocalDate, today: LocalDate?): String =
    recentDayText(day = day, today = today) ?: calendarDateText(day)

/** Today or Yesterday, or null when the day is neither. */
@Composable
internal fun recentDayText(day: LocalDate, today: LocalDate?): String? =
    when (today?.let { day.daysUntil(it) }) {
        0 -> stringResource(Res.string.history_today)
        1 -> stringResource(Res.string.history_yesterday)
        else -> null
    }

/** A record's own day, such as "Tuesday, 22 December"; another year is written out instead. */
@Composable
internal fun recordDayText(day: LocalDate): String {
    val currentYear = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).year
    }
    return if (day.year == currentYear) weekdayDateText(day) else calendarDateText(day)
}
