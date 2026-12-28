package com.eyther.lumbridge.games.common.presentation.sound

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf

/**
 * The way to the volumes, from every game.
 *
 * @param heard whether anything can be heard, a noise or the music.
 */
@Immutable
data class SoundSettings(val heard: Boolean = true, val onOpen: () -> Unit = {})

// The Games host around every game provides it.
val LocalSoundSettings = compositionLocalOf { SoundSettings() }
