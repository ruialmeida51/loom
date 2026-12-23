package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

private val Patch = Color(0xFFE9A0B4)
private val Stitch = Color(0xFFFFFBF2)
private const val SIDE = 48f

/** A square of cloth sewn on with big stitches. */
internal fun DrawScope.drawPatch(at: Offset) {
    drawRoundRect(
        color = Patch,
        topLeft = at - Offset(x = SIDE / 2, y = SIDE / 2),
        size = Size(width = SIDE, height = SIDE),
        cornerRadius = CornerRadius(9f),
    )
    drawRoundRect(
        color = Stitch,
        topLeft = at - Offset(x = SIDE / 2 - 3, y = SIDE / 2 - 3),
        size = Size(width = SIDE - 6, height = SIDE - 6),
        cornerRadius = CornerRadius(7f),
        style = Stroke(
            width = 1.8f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f)),
        ),
    )
}
