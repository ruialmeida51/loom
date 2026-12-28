package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.board.rememberDriftSeconds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.picture

private const val BREATH_SECONDS = 1.4f

/** Whoever guards the stair, breathing. @param white how much of them is white. */
@Composable
internal fun GuardPicture(
    stair: StairDomain,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
    white: () -> Float = { 0f },
) {
    val seconds by rememberDriftSeconds()
    PixelPicture(
        modifier = modifier.graphicsLayer {
            val breath = breath(seconds)
            scaleX = 1 + breath * 0.02f
            scaleY = 1 + breath * 0.04f
            transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
        },
        name = stair.picture,
        sprites = sprites,
        white = white,
    )
}

// In and out again, slowest at both ends.
private fun breath(seconds: Float): Float {
    val part = (seconds / BREATH_SECONDS) % 2
    return FastOutSlowInEasing.transform(if (part > 1) 2 - part else part)
}
