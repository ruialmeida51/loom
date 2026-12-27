package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val MOST = 160
private const val FALL = 620f

/** Square scraps that burst out and stay behind. They mean nothing to the run. */
internal class PixelBits {
    private val bits = mutableListOf<Bit>()
    private val dice = Dice(seed = 1)

    /** @param at where it is on the way, not on the board. */
    fun burst(at: Offset, count: Int, colours: List<Color>, speed: Float) = repeat(count) {
        if (bits.size == MOST) bits.removeAt(0)
        val angle = dice.roll() * 2 * PI.toFloat()
        val pace = speed * dice.between(from = 0.3f, to = 1f)
        bits += Bit(
            x = at.x,
            y = at.y,
            across = cos(angle) * pace,
            down = sin(angle) * pace - speed / 2,
            left = dice.between(from = 0.3f, to = 0.7f),
            size = PIXEL * (1 + dice.below(3)),
            colour = dice.pick(colours),
        )
    }

    fun onFrame(seconds: Float) {
        for (bit in bits) bit.move(seconds)
        bits.removeAll { it.left <= 0 }
    }

    fun DrawScope.draw(camera: RunCamera) {
        for (bit in bits) {
            drawRect(
                color = bit.colour,
                topLeft = camera.spot(x = bit.x, y = bit.y),
                size = Size(width = bit.size, height = bit.size),
            )
        }
    }

    private class Bit(
        var x: Float,
        var y: Float,
        val across: Float,
        var down: Float,
        var left: Float,
        val size: Float,
        val colour: Color,
    ) {
        fun move(seconds: Float) {
            x += across * seconds
            y += down * seconds
            down += FALL * seconds
            left -= seconds
        }
    }
}
