package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.upstairs.presentation.board.PointsBlue
import com.eyther.lumbridge.games.upstairs.presentation.board.TimesRed

private val FlameHeight = 84.dp

/**
 * Points in blue times the multiplier in red, always in that order.
 *
 * @param strength of the fire behind them, for a hand that is worth a lot of the stair.
 */
@Composable
internal fun ValueBoxes(
    points: String,
    multiplier: String,
    modifier: Modifier = Modifier,
    strength: Float = 0f,
) = Box(modifier = modifier, contentAlignment = Alignment.BottomCenter) {
    Flames(
        modifier = Modifier
            .matchParentSize()
            .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
            .height(FlameHeight),
        strength = strength,
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ValueBox(text = points, colour = PointsBlue)
        Text(text = "×", style = MaterialTheme.typography.titleLarge, color = Color.White)
        ValueBox(text = multiplier, colour = TimesRed)
    }
}

@Composable
private fun ValueBox(text: String, colour: Color) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(text) {
        scale.snapTo(1.14f)
        scale.animateTo(targetValue = 1f, animationSpec = tween(durationMillis = 160))
    }
    Text(
        modifier = Modifier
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
