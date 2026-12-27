package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** The day in as few words as are clear: Tomorrow, Sunday or 22 January. */
@Composable
internal fun planDayText(date: LocalDate, daysFromToday: Int): String =
    if (daysFromToday in -1..1) taskRelativeDayText(daysFromToday)
    else nearDayText(date = date, today = date.minus(DatePeriod(days = daysFromToday)))
