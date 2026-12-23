package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.foundation.layout.height
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBlast
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin
import kotlin.math.sqrt

private val Thread = Color(0xFFE8705A)
private val Snip = Color(0xFFFFFFFF)
private const val RUNS = 420f
private const val TURN_OF_NEEDLE = 45f

/** Tools going off. */
internal class BlastDrawing(private val sprites: SpriteSheet) {
    /** @param part how much of the step has passed, from 0 to 1. */
    fun DrawScope.draw(blast: BoxBlast, part: Float) {
        val at = BoxPlaces.middle(blast.at)
        when (blast.tool) {
            BoxToolDomain.SCISSORS_ACROSS -> drawCut(at = at, part = part, across = true)
            BoxToolDomain.SCISSORS_DOWN -> drawCut(at = at, part = part, across = false)
            BoxToolDomain.PINCUSHION -> drawPins(at = at, cells = blast.cells.size, part = part)
            BoxToolDomain.THIMBLE -> for (cell in blast.cells) {
                drawLine(
                    color = Thread,
                    start = at,
                    end = lerp(at, BoxPlaces.middle(cell), minOf(1f, part * 2)),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                    alpha = 1 - part * part,
                )
            }
            BoxToolDomain.NEEDLE -> drawFlight(
                from = at,
                to = BoxPlaces.middle(blast.target ?: blast.at),
                part = part,
            )
        }
    }

    private fun DrawScope.drawCut(at: Offset, part: Float, across: Boolean) {
        for (side in listOf(-1, 1)) {
            val run = side * part * RUNS
            val end = at + if (across) Offset(x = run, y = 0f) else Offset(x = 0f, y = run)
            drawLine(
                color = Snip,
                start = at,
                end = end,
                strokeWidth = 7f * (1 - part) + 1,
                cap = StrokeCap.Round,
            )
            drawSprite(
                sprite = sprites["scissors"],
                at = end,
                turn = (if (across) 45f else 135f) + if (side < 0) 180 else 0,
            )
        }
    }

    private fun DrawScope.drawPins(at: Offset, cells: Int, part: Float) {
        val reach = BoxPlaces.TILE * sqrt(cells.toFloat()) / 2 * (0.4f + part * 0.75f)
        drawCircle(color = Snip, radius = reach, center = at, alpha = 0.55f * (1 - part))
        drawCircle(
            color = Thread,
            radius = reach,
            center = at,
            alpha = 1 - part,
            style = Stroke(width = 5f * (1 - part) + 1),
        )
    }

    private fun DrawScope.drawFlight(from: Offset, to: Offset, part: Float) {
        val along = lerp(start = from, stop = to, fraction = part)
        val height = sin(part * PI.toFloat()) * 46
        val way = to - from
        drawLine(
            color = Thread,
            start = from,
            end = along - Offset(x = 0f, y = height),
            strokeWidth = 2.4f,
            alpha = 1 - part * 0.6f,
        )
        drawSprite(
            sprite = sprites["needle"],
            at = along - Offset(x = 0f, y = height),
            turn = atan2(way.x, -way.y) * 180 / PI.toFloat() - TURN_OF_NEEDLE,
            scale = 1.15f,
        )
    }
}
