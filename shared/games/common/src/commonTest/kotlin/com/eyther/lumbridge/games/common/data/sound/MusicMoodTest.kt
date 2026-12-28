package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MusicMoodTest {
    private val volumes = GameVolumesDomain(music = 1f)
    private val calm = MusicMood.of(volumes = volumes, intensity = 0f, hushed = false)
    private val tense = MusicMood.of(volumes = volumes, intensity = 1f, hushed = false)

    @Test
    fun aTenseMomentIsLouderAndMoreOpen() {
        assertTrue(tense.volume > calm.volume)
        assertTrue(tense.highest > calm.highest)
    }

    @Test
    fun nothingIsHeardWhileItIsHushedOrOff() {
        assertEquals(0f, MusicMood.of(volumes = volumes, intensity = 1f, hushed = true).volume)
        val off = volumes.copy(on = false)
        assertEquals(0f, MusicMood.of(volumes = off, intensity = 1f, hushed = false).volume)
    }

    @Test
    fun itGetsThereLittleByLittleAndBothWays() {
        for ((from, to) in listOf(calm to tense, tense to calm)) {
            val steps = generateSequence(from) { it.towards(to) }.take(100).toList()

            assertTrue(steps.zipWithNext().all { (a, b) -> abs(b.volume - a.volume) < 0.05f })
            assertEquals(to, steps.last())
        }
    }
}
