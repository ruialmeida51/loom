package com.eyther.lumbridge.features.dinner.presentation.mapper

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

internal const val WEEK_DAYS = 7

internal fun LocalDate.startOfWeek(): LocalDate = minus(dayOfWeek.ordinal, DateTimeUnit.DAY)

internal fun LocalDate.daysOfWeek(): List<LocalDate> =
    List(WEEK_DAYS) { index -> plus(index, DateTimeUnit.DAY) }

internal fun LocalDate.movedByWeeks(weeks: Int): LocalDate = plus(weeks, DateTimeUnit.WEEK)
