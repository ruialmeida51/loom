package com.eyther.lumbridge.features.wishlists.domain.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

// Any leap year, so 29 February can be chosen.
private const val LEAP_YEAR = 2024

/** A birthday without its year, which nobody at home needs to be told. */
data class BirthdayDomain(val month: Int, val day: Int) {
    /** The next one, counting today. Someone born on 29 February has it on the 28th most years. */
    fun next(today: LocalDate): LocalDate {
        val thisYear = inYear(year = today.year)
        return if (thisYear >= today) thisYear else inYear(year = today.year + 1)
    }

    private fun inYear(year: Int): LocalDate =
        LocalDate(year = year, month = month, day = minOf(day, daysIn(year = year, month = month)))

    companion object {
        fun daysIn(month: Int): Int = daysIn(year = LEAP_YEAR, month = month)

        private fun daysIn(year: Int, month: Int): Int {
            val first = LocalDate(year = year, month = month, day = 1)
            return first.daysUntil(first.plus(1, DateTimeUnit.MONTH))
        }
    }
}
