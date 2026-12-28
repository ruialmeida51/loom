package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlin.math.abs
import kotlin.math.pow

// Behind the noises, which say what happened.
private const val LOUDEST = 0.55f

// A calm moment is quieter, and only its low notes are heard: as if it played next door.
private const val CALM_VOLUME = 0.7f
private const val CALM_HIGHEST = 900f
private const val OPEN_HIGHEST = 14_000f

private const val STEP = 0.04f

/**
 * How the music sounds at one moment.
 *
 * @param intensity from 0, calm, to 1.
 */
internal data class MusicMood(val volume: Float, val intensity: Float) {
    // The highest pitch that is let through. Ears hear pitch in steps that multiply.
    val highest: Float
        get() = CALM_HIGHEST * (OPEN_HIGHEST / CALM_HIGHEST).pow(intensity)

    /** One step closer to [target], so that it grows into a new mood instead of jumping there. */
    fun towards(target: MusicMood): MusicMood = MusicMood(
        volume = stepped(from = volume, to = target.volume),
        intensity = stepped(from = intensity, to = target.intensity),
    )

    private fun stepped(from: Float, to: Float): Float = when {
        abs(to - from) <= STEP -> to
        to > from -> from + STEP
        else -> from - STEP
    }

    companion object {
        /** @param hushed something else has a tune of its own right now. */
        fun of(volumes: GameVolumesDomain, intensity: Float, hushed: Boolean): MusicMood {
            val share = CALM_VOLUME + (1 - CALM_VOLUME) * intensity
            return MusicMood(
                volume = if (hushed) 0f else volumes.musicHeard * share * LOUDEST,
                intensity = intensity,
            )
        }
    }
}
