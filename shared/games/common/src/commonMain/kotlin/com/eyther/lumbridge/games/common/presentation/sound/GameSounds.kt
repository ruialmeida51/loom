package com.eyther.lumbridge.games.common.presentation.sound

import androidx.compose.runtime.staticCompositionLocalOf
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain

private const val USUAL = 0.7f
private const val FAINT = 0.4f

/** What a board uses to be heard, and felt. */
class GameSounds(
    private val onPlay: (sound: GameSoundDomain, step: Int, volume: Float) -> Unit,
    private val buzzer: GameBuzzer? = null,
) {
    // The step is how far up the scale, from 0. Something that keeps going climbs.
    fun play(sound: GameSoundDomain, step: Int = 0, volume: Float = USUAL) {
        onPlay(sound, step, volume)
        // What is far away or one of a crowd is only heard.
        if (volume > FAINT) sound.buzz?.let { buzzer?.buzz(it) }
    }
}

// Silent unless somebody around the game provides it.
val LocalGameSounds = staticCompositionLocalOf { GameSounds(onPlay = { _, _, _ -> }) }
