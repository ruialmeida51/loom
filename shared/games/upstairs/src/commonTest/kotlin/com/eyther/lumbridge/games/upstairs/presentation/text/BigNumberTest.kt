package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import kotlin.test.Test
import kotlin.test.assertEquals

class BigNumberTest {

    @Test
    fun aNumberIsWrittenOutAsLongAsItFits() {
        val texts = mapOf(
            "0" to "0",
            "999" to "999",
            "1000" to "1,000",
            "999999" to "999,999",
            "1000000" to "1.00M",
            "12345678" to "12.34M",
            "999999999" to "999.99M",
            "1234000000" to "1.23B",
            "5000000000000" to "5.00T",
            "999990000000000" to "999.99T",
            "1234000000000000" to "1.23e15",
        )

        for ((digits, text) in texts) assertEquals(text, short(digits))
        assertEquals("4.56e120", short("456" + "0".repeat(118)))
    }

    @Test
    fun hundredthsOnlyShowWhenTheySaySomething() {
        assertEquals("2", hundredths("200"))
        assertEquals("1.5", hundredths("150"))
        assertEquals("1.15", hundredths("115"))
        assertEquals("0.1", hundredths("10"))
        assertEquals("1,234", hundredths("123456"))
    }

    private fun short(digits: String) =
        shortNumber(value = number(digits), thousandsMark = ",", decimalMark = ".")

    private fun hundredths(digits: String) =
        shortHundredths(value = number(digits), thousandsMark = ",", decimalMark = ".")

    private fun number(digits: String) = checkNotNull(WholeNumber.read(digits))
}
