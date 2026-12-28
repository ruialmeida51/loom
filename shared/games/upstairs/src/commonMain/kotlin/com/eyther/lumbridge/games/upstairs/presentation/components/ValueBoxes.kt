package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.upstairs.presentation.board.PointsBlue
import com.eyther.lumbridge.games.upstairs.presentation.board.TimesRed
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.HELD_SECONDS

private const val HOLDS = (HELD_SECONDS * 1_000).toInt()
private val Closer = 14.dp
private val FlameHeight = 120.dp
private val FlameInset = 6.dp

/**
 * Points in blue times the multiplier in red, always in that order.
 *
 * @param heat of the fire behind them, for a hand while it is counted.
 * @param isHeld they lean towards each other, about to become one number.
 */
@Composable
internal fun ValueBoxes(
    points: String,
    multiplier: String,
    modifier: Modifier = Modifier,
    heat: (() -> Float)? = null,
    isHeld: Boolean = false,
) = Box(modifier = modifier, contentAlignment = Alignment.BottomCenter) {
    val closer by animateDpAsState(targetValue = if (isHeld) Closer else 0.dp, tween(HOLDS))
    if (heat != null) {
        Flames(
            modifier = Modifier
                .matchParentSize()
                // The fire begins behind the numbers, not under them.
                .padding(start = FlameInset, end = FlameInset, bottom = FlameInset)
                .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                .height(FlameHeight),
            strength = heat,
        )
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ValueBox(
            modifier = Modifier.offset { IntOffset(x = closer.roundToPx(), y = 0) },
            text = points,
            colour = PointsBlue,
        )
        Text(text = "×", style = MaterialTheme.typography.titleLarge, color = Color.White)
        ValueBox(
            modifier = Modifier.offset { IntOffset(x = -closer.roundToPx(), y = 0) },
            text = multiplier,
            colour = TimesRed,
        )
    }
}

@Composable
private fun ValueBox(text: String, colour: Color, modifier: Modifier = Modifier) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(text) {
        scale.snapTo(1.3f)
        scale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 900f))
    }
    Text(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .widthIn(min = 96.dp)
            .background(color = colour, shape = RoundedCornerShape(16.dp))
            .padding(horizontal = LoomSpacing.medium, vertical = 6.dp),
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}
