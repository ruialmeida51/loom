package com.eyther.lumbridge.games.common.presentation.sound

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf

/**
 * The one switch every game has for all that can be heard.
 *
 * @param on whether anything can be heard, a noise or the music.
 */
@Immutable
data class GameSoundSwitch(val on: Boolean = true, val onTurned: () -> Unit = {})

// Games is around every game and says what it is.
val LocalGameSoundSwitch = compositionLocalOf { GameSoundSwitch() }
