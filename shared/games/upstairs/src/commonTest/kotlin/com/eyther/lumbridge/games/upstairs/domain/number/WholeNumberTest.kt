package com.eyther.lumbridge.games.upstairs.domain.number

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WholeNumberTest {

    @Test
    fun itCountsLikeAnyNumber() {
        val numbers = listOf(0L, 1, 9, 100, 999_999_999, 1_000_000_000, 1_000_000_001, 2_147_483_647)
        for (left in numbers) for (right in numbers) {
            assertEquals("${left + right}", "${number(left) + number(right)}")
            assertEquals("${(left - right).coerceAtLeast(0)}", "${number(left) - number(right)}")
            assertEquals("${left * right}", "${number(left) * number(right)}")
            assertEquals(left.compareTo(right), number(left).compareTo(number(right)))
        }
        for (divisor in listOf(1, 2, 7, 100)) {
            assertEquals("${4_611_686_014L / divisor}", "${number(4_611_686_014L) / divisor}")
        }
    }

    @Test
    fun itNeverOverflows() {
        var number = wholeNumber(1)
        repeat(300) { number *= 10 }

        assertEquals("1" + "0".repeat(300), number.toString())
        assertEquals("1" + "0".repeat(298), (number / 100).toString())
        assertTrue(number > number / 100)
        assertEquals(number, WholeNumber.read(number.toString()))
    }

    @Test
    fun aPartIsRightForSmallAndHugeNumbers() {
        assertEquals(0.5f, wholeNumber(150).partOf(wholeNumber(300)))
        var number = wholeNumber(3)
        repeat(200) { number *= 10 }
        assertEquals(1.5f, number.partOf(number * 2 / 3))
        assertEquals(0f, WholeNumber.Zero.partOf(number))
    }

    @Test
    fun onlyDigitsAreANumber() {
        assertNull(WholeNumber.read(""))
        assertNull(WholeNumber.read("-1"))
        assertNull(WholeNumber.read("1e9"))
        assertEquals(WholeNumber.Zero, WholeNumber.read("000"))
    }

    private fun number(value: Long): WholeNumber = checkNotNull(WholeNumber.read("$value"))
}
