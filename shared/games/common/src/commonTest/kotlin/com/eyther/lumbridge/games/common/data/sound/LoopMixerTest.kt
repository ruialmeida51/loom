package com.eyther.lumbridge.games.common.data.sound

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val ROUND = 5_000
private const val EVERYTHING = 1_000_000f

class LoopMixerTest {
    private val noise = Random(seed = 1).let { random ->
        ShortArray(ROUND) { random.nextInt(from = -9_000, until = 9_000).toShort() }
    }

    @Test
    fun everyRoundIsTheSameAndNothingIsLeftOut() {
        val mixer = mixer(noise)
        mixer.hear(size = ROUND)

        // The silence in front belongs to no round, and the music does not start with it.
        assertEquals(noise.toList(), mixer.hear(size = ROUND).toList())
        assertEquals(noise.toList(), mixer.hear(size = ROUND).toList())
    }

    @Test
    fun aSlowerRoundTakesLongerAndStaysWhole() {
        val wave = ShortArray(ROUND) { (9_000 * sin(2 * PI * it * 10 / ROUND)).toInt().toShort() }
        val mixer = mixer(samples = wave, pace = 0.8f)
        mixer.hear(size = 100)
        val heard = mixer.hear(size = ROUND * 3)

        val steepest = heard.toList().zipWithNext { one, next -> abs(next - one) }.max()
        assertTrue(steepest < 120, "It jumps by $steepest")
    }

    @Test
    fun aCalmMomentIsSofter() {
        val open = mixer(noise).also { it.hear(size = ROUND) }.hear(size = ROUND)
        val calm = mixer(noise).also { it.hear(size = ROUND, highest = 900f) }
            .hear(size = ROUND, highest = 900f)

        assertTrue(calm.sumOf { abs(it.toInt()) } * 3 < open.sumOf { abs(it.toInt()) })
    }

    @Test
    fun aNewVolumeIsReachedStepByStep() {
        val mixer = mixer(ShortArray(ROUND) { 10_000 })
        val rising = mixer.hear(size = 1_000)

        assertTrue(rising.first() < 50)
        assertEquals(10_000f, rising.last().toFloat(), absoluteTolerance = 50f)
        assertTrue(rising.toList().zipWithNext { one, next -> next - one }.all { it in 0..20 })
    }

    private fun mixer(samples: ShortArray, pace: Float = 1f) = LoopMixer(
        samples = ShortArray(MusicLoop.START) + samples,
        length = samples.size,
        pace = pace,
    )

    private fun LoopMixer.hear(size: Int, highest: Float = EVERYTHING): ShortArray =
        ShortArray(size).also { fill(output = it, volume = 1f, highest = highest) }
}
