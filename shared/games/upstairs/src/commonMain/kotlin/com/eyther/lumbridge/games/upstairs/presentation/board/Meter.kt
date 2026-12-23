package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

private const val HEIGHT = 12f
private const val INSET = 2f

/** A bar that shows how much life is left. */
internal fun DrawScope.drawMeter(topLeft: Offset, width: Float, part: Float, colour: Color) {
    drawRoundRect(
        color = Color(0xD9080E10),
        topLeft = topLeft,
        size = Size(width = width, height = HEIGHT),
        cornerRadius = CornerRadius(HEIGHT / 2),
    )
    val inside = HEIGHT - INSET * 2
    drawRoundRect(
        color = colour,
        topLeft = topLeft + Offset(x = INSET, y = INSET),
        size = Size(
            width = ((width - INSET * 2) * part).coerceIn(inside, width - INSET * 2),
            height = inside,
        ),
        cornerRadius = CornerRadius(inside / 2),
    )
}
