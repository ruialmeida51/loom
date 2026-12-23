package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.core.presentation.resources.weekdayName
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

private const val WEEKDAY_REACH = 6

/** [date] by its weekday within a week of [today] either way, or by its date. */
@Composable
internal fun nearDayText(date: LocalDate, today: LocalDate): String =
    if (today.daysUntil(date) in -WEEKDAY_REACH..WEEKDAY_REACH) weekdayName(date.dayOfWeek)
    else calendarShortDateText(date = date, currentYear = today.year)
