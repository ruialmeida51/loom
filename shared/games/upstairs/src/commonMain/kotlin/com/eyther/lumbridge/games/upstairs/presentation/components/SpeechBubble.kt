package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.upstairs.presentation.board.Cream
import com.eyther.lumbridge.games.upstairs.presentation.board.Night

private val Tail = 10.dp
private val TailWidth = 14.dp
private val Corner = 12.dp
private val Edge = 3.dp

/** What somebody on the board says. It pops up as soon as it is there. */
@Composable
internal fun SpeechBubble(text: String, modifier: Modifier = Modifier) {
    val size = remember(text) { Animatable(0.3f) }
    LaunchedEffect(text) {
        size.animateTo(targetValue = 1f, spring(dampingRatio = 0.45f, stiffness = 700f))
    }
    Text(
        modifier = modifier
            .graphicsLayer {
                scaleX = size.value
                scaleY = size.value
                transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
            }
            .widthIn(max = 230.dp)
            .drawBehind {
                val edge = Edge.toPx()
                val step = edge * 2
                val high = this.size.height - Tail.toPx()
                drawRoundRect(
                    color = Night,
                    size = Size(width = this.size.width, height = high),
                    cornerRadius = CornerRadius(Corner.toPx()),
                )
                // The tail is steps, like everything else in the house.
                for (index in 0..2) {
                    drawRect(
                        color = Cream,
                        topLeft = Offset(
                            x = this.size.width / 2 - TailWidth.toPx() / 2,
                            y = high - step + index * edge,
                        ),
                        size = Size(width = TailWidth.toPx() - index * step, height = step),
                    )
                }
                drawRoundRect(
                    color = Cream,
                    topLeft = Offset(x = edge, y = edge),
                    size = Size(width = this.size.width - step, height = high - step),
                    cornerRadius = CornerRadius((Corner - Edge).toPx()),
                )
            }
            .padding(horizontal = LoomSpacing.medium)
            .padding(top = LoomSpacing.small, bottom = LoomSpacing.small + Tail)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .testTag("stairs_said"),
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = Night,
        textAlign = TextAlign.Center,
    )
}
