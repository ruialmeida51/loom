package com.eyther.lumbridge.games.common.data.sound

import kotlin.test.Test
import kotlin.test.assertEquals

class WavFileTest {

    @Test
    fun samplesFollowAHeaderThatSaysHowManyThereAre() {
        val file = wavFile(samples = shortArrayOf(1, -2, 300), perSecond = 22_050)

        assertEquals(expected = 50, actual = file.size)
        assertEquals(expected = "RIFF", actual = file.decodeToString(startIndex = 0, endIndex = 4))
        assertEquals(expected = 42, actual = file.number(at = 4, bytes = 4))
        assertEquals(expected = "WAVE", actual = file.decodeToString(startIndex = 8, endIndex = 12))
        assertEquals(expected = 22_050, actual = file.number(at = 24, bytes = 4))
        assertEquals(expected = 6, actual = file.number(at = 40, bytes = 4))
        assertEquals(expected = 1, actual = file.number(at = 44, bytes = 2))
        assertEquals(expected = -2, actual = file.number(at = 46, bytes = 2).toShort().toInt())
        assertEquals(expected = 300, actual = file.number(at = 48, bytes = 2))
    }

    private fun ByteArray.number(at: Int, bytes: Int): Int =
        (0 until bytes).sumOf { index -> (this[at + index].toInt() and 0xff) shl (index * 8) }
}
