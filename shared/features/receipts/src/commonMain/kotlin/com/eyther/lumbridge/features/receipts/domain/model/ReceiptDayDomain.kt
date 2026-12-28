package com.eyther.lumbridge.features.receipts.domain.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** Finds the day of a purchase in the printed text. */
internal object ReceiptDayDomain {
    private val DayFirst = Regex("""(?<!\d)(\d{1,2})[-/.](\d{1,2})[-/.](\d{4}|\d{2})(?!\d)""")
    private val YearFirst = Regex("""(?<!\d)(\d{4})[-/.](\d{1,2})[-/.](\d{1,2})(?!\d)""")
    private const val OLDEST_MONTHS = 24

    /** A day still to come is when something ends, such as the time to bring it back. */
    fun find(rows: List<String>, today: LocalDate): LocalDate? {
        val oldest = today.minus(value = OLDEST_MONTHS, unit = DateTimeUnit.MONTH)
        return rows.firstNotNullOfOrNull { row ->
            row.days().firstOrNull { it in oldest..today }
        }
    }

    private fun String.days(): List<LocalDate> {
        val dayFirst = DayFirst.findAll(this).mapNotNull { match ->
            val (day, month, year) = match.destructured
            day(year = year, month = month, day = day)
        }
        val yearFirst = YearFirst.findAll(this).mapNotNull { match ->
            val (year, month, day) = match.destructured
            day(year = year, month = month, day = day)
        }
        return (yearFirst + dayFirst).toList()
    }

    private fun day(year: String, month: String, day: String): LocalDate? =
        LocalDate.orNull(
            year = if (year.length == 2) 2000 + year.toInt() else year.toInt(),
            month = month.toInt(),
            day = day.toInt(),
        )
}
