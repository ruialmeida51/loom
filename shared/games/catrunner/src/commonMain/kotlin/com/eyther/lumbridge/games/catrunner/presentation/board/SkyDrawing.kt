package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.catrunner.presentation.theme.Light

private const val HORIZON = 330f
private const val STARS = 26
private const val RAYS = 12
private const val DROPS = 60
private const val BOARD = 390f
private const val DROPS_REPEAT = 904f

// Parts of the sky that never fall into step, so the drops spread out evenly.
private const val ACROSS_APART = 0.7549f
private const val DOWN_APART = 0.5698f
private val Moon = Color(0xFFFFF1CC)
private val Craters = listOf(
    Offset(x = -14f, y = -10f) to 9f,
    Offset(x = 12f, y = 8f) to 12f,
    Offset(x = -6f, y = 20f) to 6f,
)

/** The sky with its moon or sun, and the weather in front of everything. */
internal class SkyDrawing {
    fun DrawScope.draw(area: Rect, light: Light, seconds: Float) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(light.colours.top, light.colours.bottom),
                startY = area.top,
                endY = HORIZON * 2,
            ),
            topLeft = area.topLeft,
            size = area.size,
        )
        val at = Offset(x = 300 - light.wayThrough * 60, y = 210f)
        if (light.sun < 0.5f) {
            drawMoon(at)
            drawStars(area)
        } else {
            drawRays(at = at, turn = seconds * 17, reach = 420f, Color(0x21FFFFFF))
            drawCircle(color = Color(0xFFFFF6C8), radius = 50f, center = at)
        }
    }

    fun DrawScope.drawFog(area: Rect, light: Light) {
        if (light.fog == 0f) return
        drawRect(
            color = light.colours.bottom,
            topLeft = Offset(x = area.left, y = 380f),
            size = Size(width = area.width, height = area.bottom - 380),
            alpha = light.fog * 0.5f,
        )
    }

    fun DrawScope.drawRain(area: Rect, light: Light, seconds: Float) {
        if (light.rain < 0.05f) return
        val columns = (area.width / BOARD).toInt() + 1
        repeat(DROPS * columns) { index ->
            val across = BOARD * columns
            val x = (index * ACROSS_APART * across - seconds * 300).mod(across) + area.left
            val y = (index * DOWN_APART * DROPS_REPEAT + seconds * 900).mod(DROPS_REPEAT) +
                area.top - 20
            drawLine(
                color = Color(0xFFBEE6F0),
                start = Offset(x = x, y = y),
                end = Offset(x = x - 6, y = y + 20),
                strokeWidth = 1.4f,
                alpha = light.rain * 0.34f,
            )
        }
    }

    /** Beams going round something, for the sun and for catnip. */
    fun DrawScope.drawRays(at: Offset, turn: Float, reach: Float, colour: Color) {
        val beam = Path().apply {
            moveTo(0f, 0f)
            lineTo(reach, -reach * 0.13f)
            lineTo(reach, reach * 0.13f)
            close()
        }
        repeat(RAYS) { index ->
            withTransform(
                transformBlock = {
                    translate(left = at.x, top = at.y)
                    rotate(degrees = turn + index * 360f / RAYS, pivot = Offset.Zero)
                },
            ) {
                drawPath(path = beam, color = colour)
            }
        }
    }

    private fun DrawScope.drawMoon(at: Offset) {
        drawCircle(color = Moon, radius = 46f, center = at)
        for ((offset, radius) in Craters) {
            drawCircle(
                color = Color(0xFFD6BE8C),
                radius = radius,
                center = at + offset,
                alpha = 0.5f,
            )
        }
    }

    private fun DrawScope.drawStars(area: Rect) {
        val columns = (area.width / BOARD).toInt() + 1
        repeat(STARS * columns) { index ->
            drawCircle(
                color = Color.White,
                radius = if (index % 3 == 0) 1.3f else 0.8f,
                center = Offset(
                    x = area.left + (index * index * 53 + index * 131).mod(390 * columns),
                    y = area.top + 40 + (index * index * 29 + index * 83).mod(260),
                ),
                alpha = 0.7f,
            )
        }
    }
}
