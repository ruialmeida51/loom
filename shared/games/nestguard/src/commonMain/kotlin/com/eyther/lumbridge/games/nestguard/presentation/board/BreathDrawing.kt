package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters

private const val STREAKS = 12
private const val FALL = 560f
private const val DARK = 0.62f

/** The stairs at night, and the Duke's breathing, which pulls and pushes everything. */
internal class BreathDrawing(
    private val letters: BoardLetters,
    private val breatheIn: String,
    private val breatheOut: String,
) {
    fun DrawScope.drawNight(area: Rect) = drawRect(
        brush = Brush.radialGradient(
            0.23f to Color.Transparent,
            1f to Color(0xFF0E0622).copy(alpha = DARK),
            center = Offset(x = 195f, y = 410f),
            radius = 520f,
        ),
        topLeft = area.topLeft,
        size = area.size,
    )

    fun DrawScope.drawGust(gust: Float, seconds: Float) {
        if (gust == 0f) return
        val pace = if (gust < 0) -420 else 260
        repeat(STREAKS) { index ->
            val across = 26f + index * 71 % 340
            val down = 150 + (index * 97 + seconds * pace).mod(FALL)
            val streak = Path().apply {
                moveTo(x = across, y = down)
                quadraticTo(x1 = across + 8, y1 = down + 18, x2 = across, y2 = down + 40)
            }
            drawPath(
                path = streak,
                color = Color.White,
                alpha = 0.5f,
                style = Stroke(width = 3f, cap = StrokeCap.Round),
            )
        }
        with(letters) {
            write(
                text = if (gust < 0) breatheIn else breatheOut,
                at = Offset(x = 195f, y = 648f),
                size = 28f,
                colour = Color.White,
                outline = Color(0xFF1A1330),
            )
        }
    }
}
