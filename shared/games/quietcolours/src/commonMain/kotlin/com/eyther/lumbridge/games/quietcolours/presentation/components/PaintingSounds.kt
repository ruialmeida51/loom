package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain

private const val SOFTLY = 0.4f
private const val NOTES = 8

/** A soft note for each piece, a chime when a colour is done and a tune for the whole picture. */
@Composable
internal fun PaintingSounds(painting: PaintingDomain, finished: Boolean) {
    val sounds = LocalGameSounds.current
    var before by remember { mutableStateOf(painting) }
    var wasFinished by remember { mutableStateOf(finished) }
    LaunchedEffect(painting) {
        val pieces = painting.painted.size
        when {
            pieces <= before.painted.size -> Unit
            painting.left.size < before.left.size -> sounds.play(GameSoundDomain.CHIME)
            else -> sounds.play(
                sound = GameSoundDomain.POP,
                step = pieces % NOTES,
                volume = SOFTLY,
            )
        }
        before = painting
    }
    LaunchedEffect(finished) {
        if (finished && !wasFinished) sounds.play(GameSoundDomain.WIN)
        wasFinished = finished
    }
}
