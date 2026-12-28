package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

private const val FROM = 260f
private const val TILT = 14f
private const val BETWEEN = 60L
private const val LATEST = 4

/**
 * Lets something fall into its place when it is first seen.
 *
 * @param order a higher one falls later.
 */
@Composable
internal fun Modifier.dropIn(order: Int): Modifier {
    val left = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        delay(order.coerceAtMost(LATEST) * BETWEEN)
        left.animateTo(0f, spring(dampingRatio = 0.58f, stiffness = 260f))
    }
    return graphicsLayer {
        translationY = -left.value * FROM * density
        rotationZ = left.value * TILT
        alpha = (2 - left.value * 2).coerceIn(0f, 1f)
    }
}
