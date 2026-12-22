package com.eyther.lumbridge.core.presentation.components.calendar.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.theme.LoomTone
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
    val expanded: Boolean,
    val showsToday: Boolean,
    val weeks: ImmutableList<ImmutableList<CalendarDayUi>>,
)

/** @param marks One dot for each kind of thing that day holds. */
@Immutable
data class CalendarDayUi(
    val date: LocalDate,
    val today: Boolean,
    val selected: Boolean,
    val inMonth: Boolean,
    val marks: ImmutableList<LoomTone>,
)
