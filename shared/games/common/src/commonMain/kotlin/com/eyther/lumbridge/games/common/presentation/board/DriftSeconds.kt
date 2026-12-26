package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay

private const val NANOS = 1_000_000_000f

/**
 * Seconds since this came on the screen, for decoration outside a [GameBoard] that never stops
 * moving. It goes on at the pace of [GameScene.DRIFT], where an animation of Compose would draw as
 * often as the screen can. Read it while drawing, not while composing.
 */
@Composable
fun rememberDriftSeconds(): State<Float> = produceState(initialValue = 0f) {
    val start = withInfiniteAnimationFrameNanos { it }
    while (true) {
        // The frame that follows takes the rest of the time.
        delay(GameScene.DRIFT * 3 / 4)
        withInfiniteAnimationFrameNanos { now -> value = (now - start) / NANOS }
    }
}
