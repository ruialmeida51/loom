package com.eyther.lumbridge.games.common.presentation.effects

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.sp

private const val MEASURED_SIZE = 32
private const val OUTLINE = 8f
private const val MOST_KEPT = 200

/**
 * Writing on a board. Each text is measured once at one size and scaled from there, because
 * measuring is too slow to repeat every frame.
 */
class BoardLetters(
    private val measurer: TextMeasurer,
    private val style: TextStyle,
) {
    private val measured = mutableMapOf<String, TextLayoutResult>()

    /** [at] is the middle of the text. */
    fun DrawScope.write(
        text: String,
        at: Offset,
        size: Float,
        colour: Color,
        outline: Color? = null,
        alpha: Float = 1f,
    ) {
        val layout = layout(text)
        val scale = size / layout.layoutInput.style.fontSize.toPx()
        val corner = Offset(
            x = at.x - layout.size.width / 2f,
            y = at.y - layout.size.height / 2f,
        )
        scale(scale = scale, pivot = at) {
            if (outline != null) {
                drawText(
                    textLayoutResult = layout,
                    color = outline,
                    topLeft = corner,
                    alpha = alpha,
                    drawStyle = Stroke(width = OUTLINE, join = StrokeJoin.Round),
                )
            }
            drawText(textLayoutResult = layout, color = colour, topLeft = corner, alpha = alpha)
        }
    }

    private fun layout(text: String): TextLayoutResult {
        if (measured.size == MOST_KEPT) measured.clear()
        return measured.getOrPut(text) {
            measurer.measure(text = text, style = style.copy(fontSize = MEASURED_SIZE.sp))
        }
    }
}
