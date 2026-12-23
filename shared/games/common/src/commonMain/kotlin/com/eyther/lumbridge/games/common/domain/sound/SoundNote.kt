package com.eyther.lumbridge.games.common.domain.sound

/**
 * One part of a noise.
 *
 * @param from the pitch it starts at in hertz. For a hiss, how bright it is.
 * @param to where the pitch has slid to by the end.
 * @param start seconds into the noise.
 * @param loudness from 0 to 1.
 * @param rise seconds until it is at its loudest. After that it fades until it ends.
 * @param wobble how far the pitch shakes, as a part of itself.
 */
data class SoundNote(
    val wave: SoundWave,
    val from: Float,
    val to: Float = from,
    val seconds: Float,
    val start: Float = 0f,
    val loudness: Float = 0.5f,
    val rise: Float = 0.004f,
    val wobble: Float = 0f,
)
