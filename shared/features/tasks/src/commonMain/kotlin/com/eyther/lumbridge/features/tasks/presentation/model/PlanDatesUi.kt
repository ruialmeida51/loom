package com.eyther.lumbridge.features.tasks.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.components.calendar.calendarDates
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private const val DAYS_AHEAD = 7

/** The days the plan is about: the [selected] one and, around [anchor], those of the calendar. */
@Immutable
data class PlanDatesUi(
    val today: LocalDate,
    val selected: LocalDate,
    val anchor: LocalDate,
    val monthOpen: Boolean,
) {
    private val calendar: List<LocalDate> = calendarDates(anchor = anchor, expanded = monthOpen)

    // Today and the week after it are always covered, wherever the calendar ends.
    private val weekAhead: ClosedRange<LocalDate> = today..today.plus(DatePeriod(days = DAYS_AHEAD))
    private val first: LocalDate = minOf(calendar.first(), selected, weekAhead.start)
    private val last: LocalDate = maxOf(calendar.last(), selected, weekAhead.endInclusive)

    // What dinners and bills are asked for, which can hold days that are not on show.
    val loaded: ClosedRange<LocalDate> = first..last

    /** Whether a bill due on [date] is close enough to list under a day of its own. */
    fun isAhead(date: LocalDate): Boolean =
        date >= today && (date in calendar || date in weekAhead)
}
