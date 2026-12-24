package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.Lifted

private const val LONGEST_SECONDS = 1f
private const val NANOS = 1_000_000_000f
private val Scraps = listOf(Gold, Lifted, Color.White, Color(0xFF6FB65A))

/** Scraps flying around the guard when a hand hits. @param part how much of the stair it took. */
@Composable
internal fun ScoreBurst(part: Float, modifier: Modifier = Modifier) {
    val confetti = remember { Confetti() }
    var left by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(part > 0) {
        if (part <= 0) return@LaunchedEffect
        confetti.burst(
            at = Offset.Zero,
            count = (18 + 70 * part.coerceAtMost(1f)).toInt(),
            colours = Scraps,
            speed = 260f,
        )
        left = LONGEST_SECONDS
        var before = withFrameNanos { it }
        while (left > 0) {
            val now = withFrameNanos { it }
            confetti.onFrame((now - before) / NANOS)
            left -= (now - before) / NANOS
            before = now
        }
    }
    Canvas(modifier) {
        if (left <= 0) return@Canvas
        val unit = density
        withTransform(
            transformBlock = {
                translate(left = size.width / 2, top = size.height / 2)
                scale(scale = unit, pivot = Offset.Zero)
            },
        ) { with(confetti) { draw() } }
    }
}
