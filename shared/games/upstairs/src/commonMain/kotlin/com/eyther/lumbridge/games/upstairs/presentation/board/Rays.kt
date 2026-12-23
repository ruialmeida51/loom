package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Light bursting out from [at], for something worth looking at. */
internal fun DrawScope.drawRays(
    at: Offset,
    radius: Float,
    turn: Float,
    colour: Color,
    alpha: Float,
    count: Int = 14,
) {
    val slice = 2 * PI.toFloat() / count
    val rays = Path()
    for (ray in 0 until count) {
        val angle = ray * slice + turn
        rays.moveTo(x = at.x, y = at.y)
        rays.lineTo(x = at.x + cos(angle) * radius, y = at.y + sin(angle) * radius)
        rays.lineTo(
            x = at.x + cos(angle + slice / 2) * radius,
            y = at.y + sin(angle + slice / 2) * radius,
        )
        rays.close()
    }
    drawPath(path = rays, color = colour, alpha = alpha)
}
