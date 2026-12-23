package com.eyther.lumbridge.features.savings.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val RingSize = 180.dp
private val RingWidth = 16.dp

/** The goal as a ring filling up, with the amounts in the middle. */
@Composable
internal fun SavingsRing(
    progress: Float,
    saved: String,
    of: String?,
    modifier: Modifier = Modifier,
) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val fill = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .size(RingSize)
            .drawBehind {
                val width = RingWidth.toPx()
                val inset = Offset(width / 2, width / 2)
                val ring = Size(size.width - width, size.height - width)
                val stroke = Stroke(width = width, cap = StrokeCap.Round)
                drawArc(
                    color = track,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = inset,
                    size = ring,
                    style = stroke,
                )
                // A round cap would show a dot for a goal nobody has added to yet.
                if (progress > 0f)
                    drawArc(
                        color = fill,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = inset,
                        size = ring,
                        style = stroke,
                    )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = saved, style = MaterialTheme.typography.headlineLarge)
            of?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
