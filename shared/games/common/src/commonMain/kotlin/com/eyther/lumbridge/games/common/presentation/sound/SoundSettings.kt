package com.eyther.lumbridge.games.common.presentation.sound

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf

/**
 * The way to the volumes, from every game.
 *
 * @param heard whether anything can be heard, a noise or the music.
 */
@Immutable
data class SoundSettings(val heard: Boolean = true, val onOpened: () -> Unit = {})

// Games is around every game and says what it is.
val LocalSoundSettings = compositionLocalOf { SoundSettings() }
