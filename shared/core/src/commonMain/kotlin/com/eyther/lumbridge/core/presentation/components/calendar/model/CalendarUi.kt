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

/** What colours a dot under a day: a kind of thing, the person it is for, or nothing special. */
@Immutable
sealed interface CalendarMarkUi {
    data class Kind(val tone: LoomTone) : CalendarMarkUi
    data class Person(val memberId: String) : CalendarMarkUi
    data object Other : CalendarMarkUi
}

/** @param marks One dot for each different kind of thing, or person, that day holds. */
@Immutable
data class CalendarDayUi(
    val date: LocalDate,
    val today: Boolean,
    val selected: Boolean,
    val inMonth: Boolean,
    val marks: ImmutableList<CalendarMarkUi>,
)
