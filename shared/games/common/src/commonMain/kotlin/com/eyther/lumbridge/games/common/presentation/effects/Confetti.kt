package com.eyther.lumbridge.games.common.presentation.effects

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val MOST_PIECES = 260
private const val FALL = 260f
private const val FLATNESS = 1.1f
private const val FADE = 3f

/** Scraps that burst out and fall. They mean nothing to the game, so nothing is saved. */
class Confetti {
    private val pieces = mutableListOf<Piece>()
    private val dice = Dice(seed = 1)

    // Nothing is in the air.
    val settled: Boolean get() = pieces.isEmpty()

    fun burst(at: Offset, count: Int, colours: List<Color>, speed: Float = 150f) {
        repeat(count) {
            if (pieces.size == MOST_PIECES) return
            val angle = dice.roll() * 2 * PI.toFloat()
            val pace = speed * dice.between(from = 0.35f, to = 1f)
            pieces += Piece(
                x = at.x,
                y = at.y,
                acrossSpeed = cos(angle) * pace,
                downSpeed = sin(angle) * pace,
                turn = dice.roll() * 360,
                spin = dice.between(from = -340f, to = 340f),
                life = dice.between(from = 0.45f, to = 0.85f),
                radius = dice.between(from = 3f, to = 6.5f),
                colour = dice.pick(colours),
            )
        }
    }

    fun onFrame(seconds: Float) {
        for (piece in pieces) piece.move(seconds)
        pieces.removeAll { it.life <= 0 }
    }

    fun DrawScope.draw() {
        for (piece in pieces) {
            withTransform(
                transformBlock = {
                    translate(left = piece.x, top = piece.y)
                    rotate(degrees = piece.turn, pivot = Offset.Zero)
                },
            ) {
                drawRect(
                    color = piece.colour,
                    topLeft = Offset(x = -piece.radius, y = -piece.radius * FLATNESS / 2),
                    size = Size(width = piece.radius * 2, height = piece.radius * FLATNESS),
                    alpha = (piece.life * FADE).coerceIn(0f, 1f),
                )
            }
        }
    }

    private class Piece(
        var x: Float,
        var y: Float,
        val acrossSpeed: Float,
        var downSpeed: Float,
        var turn: Float,
        val spin: Float,
        var life: Float,
        val radius: Float,
        val colour: Color,
    ) {
        fun move(seconds: Float) {
            x += acrossSpeed * seconds
            y += downSpeed * seconds
            downSpeed += FALL * seconds
            turn += spin * seconds
            life -= seconds
        }
    }
}
