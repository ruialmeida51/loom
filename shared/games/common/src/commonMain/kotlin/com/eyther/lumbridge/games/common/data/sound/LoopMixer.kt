package com.eyther.lumbridge.games.common.data.sound

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.floor

/**
 * Reads round and round in a tune without a seam, and softens it on the way: a low-pass filter,
 * twice in a row.
 *
 * @param length how many samples make one round, from [MusicLoop.START].
 * @param pace how many samples it moves on for each that is heard.
 */
internal class LoopMixer(
    private val samples: ShortArray,
    private val length: Int,
    private val pace: Float,
) {
    private var at = 0.0
    private var softened = 0f
    private var softenedTwice = 0f
    private var loud = 0f

    /**
     * @param volume is reached by the end of [output], so that a change never clicks.
     * @param highest pitch that is let through, in hertz.
     */
    fun fill(output: ShortArray, volume: Float, highest: Float) {
        // How much of the way to the next sample it goes. The less, the softer.
        val share = 1 - exp(-2 * PI.toFloat() * highest / MusicLoop.PER_SECOND)
        val change = (volume - loud) / output.size
        for (index in output.indices) {
            val before = floor(at).toInt()
            val part = (at - before).toFloat()
            val sound = sampleAt(before) * (1 - part) + sampleAt(before + 1) * part
            softened += (sound - softened) * share
            softenedTwice += (softened - softenedTwice) * share
            loud += change
            output[index] = (softenedTwice * loud).toInt().toShort()
            at += pace
            if (at >= length) at -= length
        }
        loud = volume
    }

    private fun sampleAt(index: Int): Float =
        samples[MusicLoop.START + index % length].toFloat()
}
