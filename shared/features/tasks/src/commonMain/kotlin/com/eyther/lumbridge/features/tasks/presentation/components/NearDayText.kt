package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.core.presentation.resources.weekdayName
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

private const val WEEKDAY_REACH = 6

/** [date] by its weekday within a week of [today], where that is unmistakable, or by its date. */
@Composable
internal fun nearDayText(date: LocalDate, today: LocalDate): String =
    if (today.daysUntil(date) in 0..WEEKDAY_REACH) weekdayName(date.dayOfWeek)
    else calendarShortDateText(date = date, currentYear = today.year)
