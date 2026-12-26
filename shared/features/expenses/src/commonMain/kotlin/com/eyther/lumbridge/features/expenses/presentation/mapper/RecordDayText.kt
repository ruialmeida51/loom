package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import kotlinx.datetime.LocalDate

/** A record's own day, such as "Tuesday, 22 December"; another year is written out instead. */
@Composable
internal fun recordDayText(day: LocalDate, today: LocalDate?): String =
    if (day.year == today?.year) weekdayDateText(day) else calendarDateText(day)
