package com.eyther.lumbridge.games.common.presentation.sound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.eyther.lumbridge.games.common.domain.sound.EASY_INTENSITY
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import kotlin.math.roundToInt

// Finer than this nobody hears.
private const val STEPS = 5

/** What a page or a board uses to change the music. */
class GameMusic(
    private val onTune: (tune: GameTuneDomain?) -> Unit = {},
    private val onIntensity: (intensity: Float) -> Unit = {},
) {
    private var owner: Any? = null
    private var step = stepOf(EASY_INTENSITY)

    /**
     * A board may ask on every frame, because only a new fifth is passed on.
     *
     * @param intensity from 0, calm and muffled, to 1. It is rounded to a fifth.
     */
    fun changeIntensity(intensity: Float) {
        val next = stepOf(intensity)
        if (next == step) return
        step = next
        onIntensity(next / STEPS.toFloat())
    }

    internal fun take(owner: Any, tune: GameTuneDomain) {
        this.owner = owner
        onTune(tune)
    }

    // The page that comes in has the music before the one that leaves is gone.
    internal fun leave(owner: Any) {
        if (this.owner != owner) return
        this.owner = null
        onTune(null)
        changeIntensity(EASY_INTENSITY)
    }

    private fun stepOf(intensity: Float) = (intensity.coerceIn(0f, 1f) * STEPS).roundToInt()
}

// Silent unless somebody around the game provides it.
val LocalGameMusic = staticCompositionLocalOf { GameMusic() }

/**
 * The tune of a page for as long as it is there. Without one, a game has the tune of its menus.
 *
 * @param intensity null when a board says it itself.
 */
@Composable
fun GameTune(music: GameMusicDomain, pace: Float = 1f, intensity: Float? = null) {
    val gameMusic = LocalGameMusic.current
    val owner = remember { Any() }
    DisposableEffect(gameMusic, music, pace) {
        gameMusic.take(owner = owner, tune = GameTuneDomain(music = music, pace = pace))
        onDispose { gameMusic.leave(owner) }
    }
    LaunchedEffect(gameMusic, intensity) { intensity?.let(gameMusic::changeIntensity) }
}
