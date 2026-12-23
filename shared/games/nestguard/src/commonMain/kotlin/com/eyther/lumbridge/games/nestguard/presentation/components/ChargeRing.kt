package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.nestguard.presentation.board.colour

private val RingWidth = 5.dp
private val RingCorner = 24.dp

/** A ring that closes clockwise from the top as [part] goes from 0 to 1. */
@Composable
internal fun Modifier.chargeRing(part: Float, colour: Color): Modifier {
    val empty = MaterialTheme.colorScheme.outlineVariant
    return drawBehind {
        val width = RingWidth.toPx()
        val stroke = Stroke(width = width, cap = StrokeCap.Round)
        val ring = ring(inset = width / 2, corner = RingCorner.toPx() - width / 2)
        drawPath(path = ring, color = empty, style = stroke)
        if (part > 0) {
            val measure = PathMeasure().apply { setPath(path = ring, forceClosed = false) }
            val done = Path()
            measure.getSegment(
                startDistance = 0f,
                stopDistance = measure.length * part,
                destination = done,
            )
            drawPath(path = done, color = colour, style = stroke)
        }
    }
}

private fun DrawScope.ring(inset: Float, corner: Float): Path {
    val right = size.width - inset
    val bottom = size.height - inset
    return Path().apply {
        moveTo(x = size.width / 2, y = inset)
        lineTo(x = right - corner, y = inset)
        quadraticTo(x1 = right, y1 = inset, x2 = right, y2 = inset + corner)
        lineTo(x = right, y = bottom - corner)
        quadraticTo(x1 = right, y1 = bottom, x2 = right - corner, y2 = bottom)
        lineTo(x = inset + corner, y = bottom)
        quadraticTo(x1 = inset, y1 = bottom, x2 = inset, y2 = bottom - corner)
        lineTo(x = inset, y = inset + corner)
        quadraticTo(x1 = inset, y1 = inset, x2 = inset + corner, y2 = inset)
        close()
    }
}
