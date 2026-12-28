package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val MOST = 160
private const val FALL = 520f
private const val UPWARDS = 50f
private const val DUST_LASTS = 0.3f
private const val DUST_FRAMES = 3
private const val FLIES_FOR = 1.6f
private const val TURNS = 460f

/** Small things that fly about and stay behind. They mean nothing to the run. */
internal class PixelBits(private val pictures: RunPictures) {
    private val bits = mutableListOf<Bit>()
    private val dice = Dice(seed = 1)

    /** @param at how far along and how high, not where on the board. */
    fun burst(at: Offset, count: Int, colours: List<Color>, speed: Float, size: Int = 2) =
        repeat(count) {
            val angle = dice.roll() * 2 * PI.toFloat()
            val pace = speed * dice.between(from = 0.4f, to = 1.2f)
            add(
                Bit(
                    x = at.x,
                    height = at.y,
                    across = cos(angle) * pace,
                    rises = sin(angle) * pace + UPWARDS,
                    left = dice.between(from = 0.35f, to = 0.7f),
                    size = size + dice.below(2).toFloat(),
                    colour = dice.pick(colours),
                ),
            )
        }

    fun dust(at: Offset, across: Float = 0f) = add(
        Bit(x = at.x, height = at.y, across = across, rises = 6f, left = DUST_LASTS, isDust = true),
    )

    /** Something whole goes over the houses, turning. */
    fun fling(sprite: String, at: Offset, across: Float = 150f, rises: Float = 190f) = add(
        Bit(
            x = at.x,
            height = at.y,
            across = across,
            rises = rises,
            left = FLIES_FOR,
            sprite = sprite,
        ),
    )

    fun clear() = bits.clear()

    fun onFrame(seconds: Float) {
        for (bit in bits) bit.move(seconds)
        bits.removeAll { it.left <= 0 }
    }

    fun DrawScope.draw(camera: RunCamera) {
        for (bit in bits) {
            val at = camera.spot(x = bit.x, height = bit.height)
            when {
                bit.isDust -> with(pictures) {
                    val frame = ((1 - bit.left / DUST_LASTS) * DUST_FRAMES).toInt()
                    draw(name = "dust_${frame.coerceIn(0, DUST_FRAMES - 1)}", at = at)
                }
                bit.sprite != null ->
                    with(pictures) { draw(name = bit.sprite, at = at, turn = bit.turn) }
                else -> drawBlock(at, across = 0f, down = 0f, bit.size, bit.size, bit.colour)
            }
        }
    }

    private fun add(bit: Bit) {
        if (bits.size == MOST) bits.removeAt(0)
        bits += bit
    }

    private class Bit(
        var x: Float,
        var height: Float,
        val across: Float,
        var rises: Float,
        var left: Float,
        val size: Float = 0f,
        val colour: Color = Color.White,
        val sprite: String? = null,
        val isDust: Boolean = false,
    ) {
        var turn = 0f

        fun move(seconds: Float) {
            x += across * seconds
            height += rises * seconds
            left -= seconds
            if (isDust) return
            rises -= FALL * seconds
            turn += TURNS * seconds
        }
    }
}
