package com.eyther.lumbridge.core.presentation.components.calendar.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate

/**
 * What a calendar shows: the week or the whole month around [anchor].
 *
 * @param expanded Whether the month is open; folded, only one week shows.
 */
@Immutable
data class CalendarUi(
    val anchor: LocalDate,
    val today: LocalDate,
    val expanded: Boolean,
    val showsToday: Boolean,
    val weeks: ImmutableList<ImmutableList<CalendarDayUi>>,
)

/** @param dots One for each thing that day holds, up to a few. */
@Immutable
data class CalendarDayUi(
    val date: LocalDate,
    val today: Boolean,
    val selected: Boolean,
    val inMonth: Boolean,
    val dots: Int,
)
