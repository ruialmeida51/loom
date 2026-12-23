package com.eyther.lumbridge.features.wishlists.domain

import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class BirthdayDomainTest {
    @Test
    fun theNextOneIsTodayThisYearOrNextYear() {
        val birthday = BirthdayDomain(month = 8, day = 9)

        assertEquals(LocalDate(2026, 8, 9), birthday.next(today = LocalDate(2026, 8, 9)))
        assertEquals(LocalDate(2027, 8, 9), birthday.next(today = LocalDate(2026, 8, 10)))
    }

    @Test
    fun aLeapDayBirthdayFallsOnThe28thMostYears() {
        val birthday = BirthdayDomain(month = 2, day = 29)

        assertEquals(LocalDate(2027, 2, 28), birthday.next(today = LocalDate(2026, 12, 23)))
        assertEquals(LocalDate(2028, 2, 29), birthday.next(today = LocalDate(2028, 2, 28)))
    }

    @Test
    fun everyDayOfTheLongestYearCanBePicked() {
        assertEquals(29, BirthdayDomain.daysIn(month = 2))
        assertEquals(30, BirthdayDomain.daysIn(month = 4))
        assertEquals(31, BirthdayDomain.daysIn(month = 12))
    }
}
