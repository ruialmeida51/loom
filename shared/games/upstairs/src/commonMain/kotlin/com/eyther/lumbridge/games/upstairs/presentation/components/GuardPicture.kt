package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.board.rememberDriftSeconds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import kotlin.math.sin

private const val BREATH_SECONDS = 1.4f
private const val SHUDDER_MILLIS = 420

/**
 * Whoever guards the stair, breathing.
 *
 * @param hurt how much of the stair a hand just took, from 0 to 1, while it is on the screen.
 */
@Composable
internal fun GuardPicture(
    stair: StairDomain,
    hurt: Float,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
) {
    val seconds by rememberDriftSeconds()
    val shudder = remember { Animatable(0f) }
    LaunchedEffect(hurt > 0) {
        if (hurt > 0) {
            shudder.snapTo(1f)
            shudder.animateTo(targetValue = 0f, animationSpec = tween(SHUDDER_MILLIS))
        }
    }
    PixelPicture(
        modifier = modifier.graphicsLayer {
            val breath = breath(seconds)
            val strength = 4 + 10 * hurt.coerceAtMost(1f)
            translationX = sin(shudder.value * 26) * shudder.value * strength * density
            scaleX = 1 + breath * 0.02f
            scaleY = 1 + breath * 0.04f
            transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
        },
        name = stair.picture,
        sprites = sprites,
    )
}

// In and out again, slowest at both ends.
private fun breath(seconds: Float): Float {
    val part = (seconds / BREATH_SECONDS) % 2
    return FastOutSlowInEasing.transform(if (part > 1) 2 - part else part)
}
