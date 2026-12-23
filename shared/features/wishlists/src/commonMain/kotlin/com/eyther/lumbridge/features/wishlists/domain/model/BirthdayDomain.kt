package com.eyther.lumbridge.features.wishlists.domain.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number
import kotlinx.datetime.plus

private const val LEAP_DAY = 29
private const val LEAP_YEAR = 2024
private const val YEAR_CYCLE = 4
private const val CENTURY = 100
private const val CENTURY_CYCLE = 400

/** A birthday without its year, which nobody at home needs to be told. */
data class BirthdayDomain(val month: Int, val day: Int) {
    /** The next one, counting today. Someone born on 29 February has it on the 28th most years. */
    fun next(today: LocalDate): LocalDate {
        val thisYear = inYear(year = today.year)
        return if (thisYear >= today) thisYear else inYear(year = today.year + 1)
    }

    private fun inYear(year: Int): LocalDate {
        val leapDay = month == Month.FEBRUARY.number && day == LEAP_DAY
        return LocalDate(
            year = year,
            month = month,
            day = if (leapDay && !year.isLeap()) day - 1 else day,
        )
    }

    private fun Int.isLeap(): Boolean =
        this % YEAR_CYCLE == 0 && (this % CENTURY != 0 || this % CENTURY_CYCLE == 0)

    companion object {
        fun daysIn(month: Int): Int {
            val first = LocalDate(year = LEAP_YEAR, month = month, day = 1)
            return first.daysUntil(first.plus(1, DateTimeUnit.MONTH))
        }
    }
}
