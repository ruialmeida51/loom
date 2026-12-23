package com.eyther.lumbridge.core.presentation

import com.eyther.lumbridge.core.presentation.components.calendar.calendarDates
import com.eyther.lumbridge.core.presentation.components.calendar.calendarStep
import com.eyther.lumbridge.core.presentation.components.calendar.calendarUi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class CalendarDatesTest {
    private val tuesday = LocalDate(2026, 12, 22)

    @Test
    fun aFoldedCalendarShowsTheMondayFirstWeek() {
        val week = calendarDates(anchor = tuesday, expanded = false)
        assertEquals(LocalDate(2026, 12, 21), week.first())
        assertEquals(LocalDate(2026, 12, 27), week.last())
    }

    @Test
    fun anOpenCalendarShowsTheMonthInFullWeeks() {
        val month = calendarDates(anchor = tuesday, expanded = true)
        assertEquals(LocalDate(2026, 11, 30), month.first())
        assertEquals(LocalDate(2027, 1, 3), month.last())
        assertEquals(0, month.size % 7)
    }

    @Test
    fun arrowsMoveByWhatIsOnShow() {
        assertEquals(
            LocalDate(2026, 12, 29),
            calendarStep(anchor = tuesday, expanded = false, forward = true),
        )
        // From the 31st, a month back must not skip a short month.
        assertEquals(
            LocalDate(2027, 2, 1),
            calendarStep(anchor = LocalDate(2027, 3, 31), expanded = true, forward = false),
        )
    }

    @Test
    fun todayIsMissedOnlyWhenItIsOutOfSight() {
        fun calendar(anchor: LocalDate) =
            calendarUi(
                anchor = anchor,
                expanded = false,
                selected = tuesday,
                today = tuesday,
                marks = emptyMap(),
            )
        assertTrue(calendar(tuesday).showsToday)
        assertFalse(calendar(LocalDate(2026, 12, 29)).showsToday)
    }
}
