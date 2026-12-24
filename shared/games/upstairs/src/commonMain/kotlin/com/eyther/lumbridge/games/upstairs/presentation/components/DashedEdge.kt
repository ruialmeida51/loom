package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The outline of a place where nothing lies yet. */
internal fun Modifier.dashedEdge(corner: Dp): Modifier = drawBehind {
    drawRoundRect(
        color = Color(0xFF3E6A6E),
        topLeft = Offset(x = 1.dp.toPx(), y = 1.dp.toPx()),
        size = Size(width = size.width - 2.dp.toPx(), height = size.height - 2.dp.toPx()),
        cornerRadius = CornerRadius(corner.toPx()),
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
        ),
    )
}
