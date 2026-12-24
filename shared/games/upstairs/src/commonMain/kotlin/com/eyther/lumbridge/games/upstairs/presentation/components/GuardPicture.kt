package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.rule
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.Track
import com.eyther.lumbridge.games.upstairs.presentation.board.drawPicture
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import kotlin.math.sin

private const val SPAN = 100f
private const val BREATH_MILLIS = 1_400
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
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
) {
    val breath by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(BREATH_MILLIS),
            repeatMode = RepeatMode.Reverse,
        ),
    )
    val shudder = remember { Animatable(0f) }
    LaunchedEffect(hurt > 0) {
        if (hurt > 0) {
            shudder.snapTo(1f)
            shudder.animateTo(targetValue = 0f, animationSpec = tween(SHUDDER_MILLIS))
        }
    }
    val picture = stair.rule?.picture ?: stair.guard.picture
    SpriteImage(modifier = modifier, span = SPAN) { middle ->
        val shake = sin(shudder.value * 26) * shudder.value * (4 + 10 * hurt.coerceAtMost(1f))
        drawOval(
            color = Track,
            topLeft = middle + Offset(x = -34f, y = 28f),
            size = Size(width = 68f, height = 12f),
        )
        drawPicture(
            sprites = sprites,
            picture = picture,
            at = middle + Offset(x = shake, y = 8f - breath * 3),
            scale = 1.05f + breath * 0.03f,
        )
    }
}
