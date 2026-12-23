package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import kotlinx.collections.immutable.ImmutableList

private val TrendHeight = 104.dp
private val LineWidth = 2.5.dp
private val DotRadius = 4.dp

/** A line over time, filled down to zero so a small change does not look like a big one. */
@Composable
internal fun TrendLine(
    values: ImmutableList<Long>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val line = LoomColors.action
    val fill = LoomColors.tone(LoomTone.MINT).container
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(TrendHeight)
            .semantics { contentDescription = description },
    ) {
        val points = trendPoints(values)
        if (points.size < 2) return@Canvas

        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { point -> lineTo(point.x, point.y) }
        }
        val area = Path().apply {
            addPath(path)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        drawPath(path = area, color = fill)
        drawPath(
            path = path,
            color = line,
            style = Stroke(
                width = LineWidth.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
        drawCircle(color = line, radius = DotRadius.toPx(), center = points.last())
    }
}

/** Evenly spaced points, leaving room for the last one's dot at the top and the end. */
private fun DrawScope.trendPoints(values: List<Long>): List<Offset> {
    val room = DotRadius.toPx()
    val highest = values.maxOrNull()?.coerceAtLeast(1L) ?: return emptyList()
    val step = (size.width - room) / (values.size - 1).coerceAtLeast(1)

    return values.mapIndexed { index, value ->
        val share = value.toFloat() / highest
        Offset(x = index * step, y = size.height - share * (size.height - room))
    }
}
