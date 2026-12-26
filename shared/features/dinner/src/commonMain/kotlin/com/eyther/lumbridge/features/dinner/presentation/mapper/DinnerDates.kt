package com.eyther.lumbridge.features.dinner.presentation.mapper

import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPeriodUi
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

internal const val WEEK_DAYS = 7

internal fun sevenDaysFrom(first: LocalDate): List<LocalDate> =
    List(WEEK_DAYS) { index -> first.plus(index, DateTimeUnit.DAY) }

/** The seven days of a page, [weeksMoved] weeks before or after the ones it opens on. */
internal fun DinnerPeriodUi.daysFrom(today: LocalDate, weeksMoved: Int): List<LocalDate> {
    val weeksAway = when (this) {
        DinnerPeriodUi.NEXT -> 0
        DinnerPeriodUi.EARLIER -> weeksMoved - 1
        DinnerPeriodUi.LATER -> weeksMoved + 1
    }
    return sevenDaysFrom(first = today.plus(weeksAway, DateTimeUnit.WEEK))
}
