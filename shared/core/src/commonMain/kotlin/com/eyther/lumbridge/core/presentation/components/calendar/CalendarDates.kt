package com.eyther.lumbridge.core.presentation.components.calendar

import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarDayUi
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarMarkUi
import com.eyther.lumbridge.core.presentation.components.calendar.model.CalendarUi
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

private const val DAYS_IN_WEEK = 7
private const val MAXIMUM_MARKS = 3

/** The days a calendar shows around [anchor]: one Monday-first week, or the month's full weeks. */
fun calendarDates(anchor: LocalDate, expanded: Boolean): List<LocalDate> {
    val first = if (expanded) anchor.startOfMonth() else anchor
    val last = if (expanded) {
        first.plus(DatePeriod(months = 1)).minus(DatePeriod(days = 1))
    } else {
        anchor
    }
    val end = last.startOfWeek().plus(DatePeriod(days = DAYS_IN_WEEK - 1))
    return generateSequence(first.startOfWeek()) { it.plus(DatePeriod(days = 1)) }
        .takeWhile { it <= end }
        .toList()
}

/** Where the arrows lead: a month away while the month is open, a week away while it is folded. */
fun calendarStep(anchor: LocalDate, expanded: Boolean, forward: Boolean): LocalDate {
    val from = if (expanded) anchor.startOfMonth() else anchor
    val step = if (expanded) DatePeriod(months = 1) else DatePeriod(days = DAYS_IN_WEEK)
    return if (forward) from.plus(step) else from.minus(step)
}

/** [marks] holds the dots of each day that has any, the ones that matter most first. */
fun calendarUi(
    anchor: LocalDate,
    expanded: Boolean,
    selected: LocalDate,
    today: LocalDate,
    marks: Map<LocalDate, Set<CalendarMarkUi>>,
): CalendarUi {
    val days = calendarDates(anchor = anchor, expanded = expanded).map { date ->
        CalendarDayUi(
            date = date,
            today = date == today,
            selected = date == selected,
            inMonth = date.month == anchor.month,
            marks = marks[date].orEmpty().take(MAXIMUM_MARKS).toImmutableList(),
        )
    }
    return CalendarUi(
        anchor = anchor,
        expanded = expanded,
        showsToday = days.any { it.today },
        weeks = days.chunked(DAYS_IN_WEEK) { it.toImmutableList() }.toImmutableList(),
    )
}

private fun LocalDate.startOfMonth(): LocalDate = LocalDate(year = year, month = month, day = 1)

private fun LocalDate.startOfWeek(): LocalDate =
    minus(DatePeriod(days = dayOfWeek.isoDayNumber - 1))
