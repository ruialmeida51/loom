package com.eyther.lumbridge.games.common.data.sound

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.floor

/**
 * Reads round and round in a tune without a seam, and softens it on the way.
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
    private var first = 0f
    private var second = 0f
    private var loud = 0f

    /**
     * @param volume is reached by the end of [heard], so that a change never clicks.
     * @param highest pitch that is let through, in hertz.
     */
    fun fill(heard: ShortArray, volume: Float, highest: Float) {
        val follows = 1 - exp(-2 * PI.toFloat() * highest / MusicLoop.PER_SECOND)
        val change = (volume - loud) / heard.size
        for (index in heard.indices) {
            val before = floor(at).toInt()
            val part = (at - before).toFloat()
            val sound = sampleAt(before) * (1 - part) + sampleAt(before + 1) * part
            first += (sound - first) * follows
            second += (first - second) * follows
            loud += change
            heard[index] = (second * loud).toInt().toShort()
            at += pace
            if (at >= length) at -= length
        }
        loud = volume
    }

    private fun sampleAt(index: Int): Float =
        samples[MusicLoop.START + index % length].toFloat()
}
