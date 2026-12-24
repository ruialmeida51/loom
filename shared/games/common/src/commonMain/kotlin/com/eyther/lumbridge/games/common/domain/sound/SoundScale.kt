package com.eyther.lumbridge.games.common.domain.sound

import kotlin.math.pow
import kotlin.math.roundToInt

private const val HALF_TONES = 12f

// Up a scale without a wrong note in it, so that a long chain always sounds right.
private val Scale = listOf(0, 2, 4, 7, 9, 12, 14, 16)

/** Lets a noise climb. */
object SoundScale {
    // How many times in a row a noise can climb. After that it stays as high as it is.
    val steps: Int = Scale.size

    /** @param step how far up the scale, from 0, which is the noise as it was. */
    fun raise(samples: ShortArray, step: Int): ShortArray {
        val pitch = 2f.pow(Scale[step.coerceIn(Scale.indices)] / HALF_TONES)
        return ShortArray((samples.size / pitch).toInt()) { index ->
            val at = index * pitch
            val before = at.toInt()
            val after = (before + 1).coerceAtMost(samples.lastIndex)
            val part = at - before
            (samples[before] * (1 - part) + samples[after] * part).roundToInt().toShort()
        }
    }
}
