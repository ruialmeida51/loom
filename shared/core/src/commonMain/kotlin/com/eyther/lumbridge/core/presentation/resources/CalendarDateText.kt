package com.eyther.lumbridge.core.presentation.resources

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.calendar_april
import com.eyther.lumbridge.core.generated.resources.calendar_august
import com.eyther.lumbridge.core.generated.resources.calendar_date
import com.eyther.lumbridge.core.generated.resources.calendar_date_without_year
import com.eyther.lumbridge.core.generated.resources.calendar_december
import com.eyther.lumbridge.core.generated.resources.calendar_february
import com.eyther.lumbridge.core.generated.resources.calendar_friday
import com.eyther.lumbridge.core.generated.resources.calendar_january
import com.eyther.lumbridge.core.generated.resources.calendar_july
import com.eyther.lumbridge.core.generated.resources.calendar_june
import com.eyther.lumbridge.core.generated.resources.calendar_march
import com.eyther.lumbridge.core.generated.resources.calendar_may
import com.eyther.lumbridge.core.generated.resources.calendar_monday
import com.eyther.lumbridge.core.generated.resources.calendar_month_year
import com.eyther.lumbridge.core.generated.resources.calendar_november
import com.eyther.lumbridge.core.generated.resources.calendar_october
import com.eyther.lumbridge.core.generated.resources.calendar_range
import com.eyther.lumbridge.core.generated.resources.calendar_range_in_month
import com.eyther.lumbridge.core.generated.resources.calendar_saturday
import com.eyther.lumbridge.core.generated.resources.calendar_september
import com.eyther.lumbridge.core.generated.resources.calendar_sunday
import com.eyther.lumbridge.core.generated.resources.calendar_thursday
import com.eyther.lumbridge.core.generated.resources.calendar_today
import com.eyther.lumbridge.core.generated.resources.calendar_tuesday
import com.eyther.lumbridge.core.generated.resources.calendar_wednesday
import com.eyther.lumbridge.core.generated.resources.calendar_weekday_date
import com.eyther.lumbridge.core.generated.resources.calendar_yesterday
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource

// The first three letters say which one in English and Portuguese alike.
private const val SHORT_NAME = 3

/** A calendar label whose ordering and month names follow the selected resource language. */
@Composable
fun calendarDateText(date: LocalDate): String =
    calendarDateText(day = date.dayOfMonth, month = date.month, year = date.year)

/** A day with its weekday and no year, such as "Tuesday, 22 December". */
@Composable
fun weekdayDateText(date: LocalDate): String =
    stringResource(
        Res.string.calendar_weekday_date,
        weekdayName(date.dayOfWeek),
        calendarDateText(day = date.dayOfMonth, month = date.month),
    )

/** The first letters of a weekday, for a calendar's columns. */
@Composable
fun shortWeekdayText(day: DayOfWeek): String = weekdayName(day).take(SHORT_NAME)

/** The month a calendar shows, such as "December 2026". */
@Composable
fun monthYearText(date: LocalDate): String =
    stringResource(Res.string.calendar_month_year, monthName(date.month), date.year)
        .replaceFirstChar { it.uppercase() }

/** A month's own name, such as "December". */
@Composable
fun calendarMonthText(date: LocalDate): String = monthName(date.month)

/** The first letters of a month, such as "Dec", for a tile with a day in it. */
@Composable
fun shortMonthText(date: LocalDate): String = monthName(date.month).take(SHORT_NAME)

/** A week in words, such as "21–27 December", naming both months when it crosses into another. */
@Composable
fun dateRangeText(first: LocalDate, last: LocalDate): String {
    val end = calendarDateText(day = last.day, month = last.month)
    return if (first.month == last.month) {
        stringResource(Res.string.calendar_range_in_month, first.day, end)
    } else {
        stringResource(
            Res.string.calendar_range,
            calendarDateText(day = first.day, month = first.month),
            end,
        )
    }
}

@Composable
fun weekdayName(day: DayOfWeek): String =
    stringResource(
        when (day) {
            DayOfWeek.MONDAY -> Res.string.calendar_monday
            DayOfWeek.TUESDAY -> Res.string.calendar_tuesday
            DayOfWeek.WEDNESDAY -> Res.string.calendar_wednesday
            DayOfWeek.THURSDAY -> Res.string.calendar_thursday
            DayOfWeek.FRIDAY -> Res.string.calendar_friday
            DayOfWeek.SATURDAY -> Res.string.calendar_saturday
            DayOfWeek.SUNDAY -> Res.string.calendar_sunday
        },
    )

/** A day as people say it: Today, Yesterday, or its date, with the year only when it differs. */
@Composable
fun dayText(day: LocalDate, today: LocalDate?): String =
    recentDayText(day = day, today = today)
        ?: if (day.year == today?.year) calendarDateText(day = day.day, month = day.month)
        else calendarDateText(day)

/** Today or Yesterday, or null when the day is neither. */
@Composable
fun recentDayText(day: LocalDate, today: LocalDate?): String? =
    when (today?.let { day.daysUntil(it) }) {
        0 -> stringResource(Res.string.calendar_today)
        1 -> stringResource(Res.string.calendar_yesterday)
        else -> null
    }

/**
 * A short date for scanning lists, such as "1 Dec", with the year only when it is not
 * [currentYear]. Month names shorten to their first three letters in English and Portuguese alike.
 */
@Composable
fun calendarShortDateText(date: LocalDate, currentYear: Int): String {
    val month = monthName(date.month).take(SHORT_NAME)
    return if (date.year == currentYear)
        stringResource(Res.string.calendar_date_without_year, date.dayOfMonth, month)
    else stringResource(Res.string.calendar_date, date.dayOfMonth, month, date.year)
}

@Composable
fun calendarDateText(day: Int, month: Month, year: Int? = null): String {
    val monthName = monthName(month)
    return if (year == null) stringResource(Res.string.calendar_date_without_year, day, monthName)
    else stringResource(Res.string.calendar_date, day, monthName, year)
}

@Composable
private fun monthName(month: Month): String =
    stringResource(
        when (month) {
            Month.JANUARY -> Res.string.calendar_january
            Month.FEBRUARY -> Res.string.calendar_february
            Month.MARCH -> Res.string.calendar_march
            Month.APRIL -> Res.string.calendar_april
            Month.MAY -> Res.string.calendar_may
            Month.JUNE -> Res.string.calendar_june
            Month.JULY -> Res.string.calendar_july
            Month.AUGUST -> Res.string.calendar_august
            Month.SEPTEMBER -> Res.string.calendar_september
            Month.OCTOBER -> Res.string.calendar_october
            Month.NOVEMBER -> Res.string.calendar_november
            Month.DECEMBER -> Res.string.calendar_december
        },
    )
