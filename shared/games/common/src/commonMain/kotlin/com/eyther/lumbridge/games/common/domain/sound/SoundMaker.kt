package com.eyther.lumbridge.games.common.domain.sound

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private const val HALF_TONES = 12f
private const val WOBBLES = 11f
private const val FADES = 4.5f
private const val HIGHEST = 0.92f

// An ear hears how loud a moment is, not how high its highest wave.
private const val LOUDNESS = 0.17f
private const val MOMENTS = 20
private const val TURN = 2 * PI.toFloat()

// Up a scale without a wrong note in it, so that a long chain always sounds right.
private val Scale = listOf(0, 2, 4, 7, 9, 12, 14, 16)

/** Turns the notes of a noise into what a loudspeaker needs. */
object SoundMaker {
    const val PER_SECOND = 22_050

    // How many times in a row a noise can climb. After that it stays as high as it is.
    val steps: Int = Scale.size

    /** @param step how far up the scale, from 0. */
    fun make(sound: GameSoundDomain, step: Int = 0): ShortArray {
        val notes = sound.notes
        val pitch = 2f.pow(Scale[step.coerceIn(Scale.indices)] / HALF_TONES)
        val mix = FloatArray((notes.maxOf { it.start + it.seconds } * PER_SECOND).roundToInt())
        for (note in notes) add(note = note, pitch = pitch, mix = mix)
        val gain = gain(mix)
        return ShortArray(mix.size) { (mix[it] * gain * Short.MAX_VALUE).roundToInt().toShort() }
    }

    // Every noise is as loud as the next, so a volume means the same for all of them.
    private fun gain(mix: FloatArray): Float {
        val heard = mix.asIterable()
            .chunked(PER_SECOND / MOMENTS)
            .maxOf { moment -> sqrt(moment.sumOf { (it * it).toDouble() } / moment.size) }
        val highest = mix.maxOf { abs(it) }
        return minOf(LOUDNESS / heard.toFloat(), HIGHEST / highest)
    }

    private fun add(note: SoundNote, pitch: Float, mix: FloatArray) {
        val first = (note.start * PER_SECOND).roundToInt()
        val length = (note.seconds * PER_SECOND).roundToInt().coerceAtMost(mix.size - first)
        val luck = Random(seed = 1)
        var turned = 0f
        var hiss = 0f
        for (index in 0 until length) {
            val part = index / length.toFloat()
            val at = index / PER_SECOND.toFloat()
            val slid = note.from * (note.to / note.from).pow(part)
            val hertz = slid * pitch * (1 + note.wobble * sin(TURN * WOBBLES * at))
            turned = (turned + hertz / PER_SECOND) % 1f
            // The brighter a hiss, the faster it may change.
            val change = (TURN * hertz / PER_SECOND).coerceAtMost(1f)
            hiss += (luck.nextFloat() * 2 - 1 - hiss) * change
            val wave = when (note.wave) {
                SoundWave.ROUND -> sin(TURN * turned)
                SoundWave.REEDY -> sin(TURN * turned) * 0.7f + sin(TURN * turned * 3) * 0.3f
                SoundWave.BUZZ -> turned * 2 - 1
                SoundWave.HISS -> hiss
            }
            mix[first + index] += wave * note.loudness * loudness(note = note, at = at, part = part)
        }
    }

    // Up quickly and away slowly, and always silent at the end so that it does not click.
    private fun loudness(note: SoundNote, at: Float, part: Float): Float {
        val risen = (at / note.rise).coerceAtMost(1f)
        return risen * exp(-FADES * part) * (1 - part)
    }
}
