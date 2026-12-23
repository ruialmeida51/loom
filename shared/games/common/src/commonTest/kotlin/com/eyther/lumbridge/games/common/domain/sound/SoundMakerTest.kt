package com.eyther.lumbridge.games.common.domain.sound

import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SoundMakerTest {

    @Test
    fun everyNoiseIsHeardAndEndsQuietly() {
        for (sound in GameSoundDomain.entries) {
            for (step in 0 until SoundMaker.steps) {
                val samples = SoundMaker.make(sound = sound, step = step)
                val loudest = samples.maxOf { abs(it.toInt()) }

                assertTrue(loudness(samples) in 4_000.0..5_700.0, "$sound at $step is off")
                assertTrue(loudest < Short.MAX_VALUE, "$sound at $step is cut off")
                assertTrue(abs(samples.last().toInt()) < 300, "$sound at $step clicks at its end")
            }
        }
    }

    @Test
    fun noiseIsOverBeforeTheNextOneMatters() {
        for (sound in GameSoundDomain.entries) {
            val seconds = SoundMaker.make(sound).size / SoundMaker.PER_SECOND.toFloat()

            assertTrue(seconds in 0.03f..2.5f, "$sound takes $seconds seconds")
        }
    }

    @Test
    fun climbingEndsAtTheTopOfTheScale() {
        val top = SoundMaker.make(sound = GameSoundDomain.POP, step = SoundMaker.steps - 1)

        val beyond = SoundMaker.make(sound = GameSoundDomain.POP, step = 40)

        assertContentEquals(top, beyond)
    }

    @Test
    fun climbingRaisesTheNote() {
        val low = crossings(SoundMaker.make(sound = GameSoundDomain.CHIME, step = 0))
        val high = crossings(SoundMaker.make(sound = GameSoundDomain.CHIME, step = 5))

        // The sixth step is an octave up, which is twice as many waves.
        assertEquals(expected = 2f, actual = high / low.toFloat(), absoluteTolerance = 0.2f)
    }

    // The loudest twentieth of a second.
    private fun loudness(samples: ShortArray): Double =
        samples.toList()
            .chunked(SoundMaker.PER_SECOND / 20)
            .maxOf { moment -> sqrt(moment.sumOf { it.toDouble() * it } / moment.size) }

    private fun crossings(samples: ShortArray): Int =
        samples.toList().zipWithNext().count { (before, after) -> before < 0 && after >= 0 }
}
