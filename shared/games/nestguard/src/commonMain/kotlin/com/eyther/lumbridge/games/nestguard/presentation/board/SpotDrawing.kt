package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestHelper
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlin.math.abs
import kotlin.math.sin

private const val SPOT_RADIUS = 21f
private const val HELPER_SCALE = 1.12f
private const val PLUS = 6f
private const val SPINS = 760f

/** Building spots, and whoever stands on them. */
internal class SpotDrawing(
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val view: BoardView,
    private val colours: RoomColours,
) {
    // How long ago somebody arrived or changed, for a bounce.
    private val changed = mutableMapOf<BoardSpot, Float>()
    private val dashes = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))

    // Nobody is bouncing.
    val settled: Boolean get() = changed.isEmpty()

    fun onChanged(at: BoardSpot) {
        changed[at] = 0f
    }

    fun onFrame(seconds: Float) {
        for (at in changed.keys.toList()) {
            val age = changed.getValue(at) + seconds
            if (age > BOUNCE_SECONDS) changed -= at else changed[at] = age
        }
    }

    /** @param calling the spots breathe, to say that something can go there. */
    fun DrawScope.drawFree(at: BoardSpot, chosen: Boolean, calling: Boolean, seconds: Float) {
        val middle = view.place(at)
        val breath = if (calling || chosen) 1 + 0.08f * sin(seconds * 5) else 1f
        drawCircle(
            color = colours.road,
            radius = SPOT_RADIUS * breath,
            center = middle,
            alpha = if (chosen) 1f else 0.72f,
        )
        drawCircle(
            color = colours.spot,
            radius = SPOT_RADIUS * breath,
            center = middle,
            style = Stroke(width = if (chosen) 3.5f else 2.2f, pathEffect = dashes),
        )
        for (arm in listOf(Offset(x = PLUS, y = 0f), Offset(x = 0f, y = PLUS))) {
            drawLine(
                color = colours.spot,
                start = middle - arm,
                end = middle + arm,
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }
    }

    fun DrawScope.drawTaken(helper: NestHelper, seconds: Float) {
        val middle = view.place(helper.at)
        drawCircle(
            color = colours.road,
            radius = SPOT_RADIUS,
            center = middle + Offset(x = 0f, y = 3f),
            alpha = 0.6f,
        )
        val spinning = helper.way == WayDomain.WHIRL && helper.kick > 0 && !helper.asleep
        drawHelper(
            sprites = sprites,
            helper = helper.helper,
            at = middle - Offset(x = 0f, y = 4f),
            scale = HELPER_SCALE * bounce(helper.at),
            way = helper.way,
            kick = if (spinning) 0f else helper.kick,
            turn = if (spinning) sin(seconds * SPINS / 40) * 24 else 0f,
        )
        drawLevel(helper = helper, at = middle + Offset(x = 0f, y = 25f))
        if (helper.asleep) drawSleep(at = middle, seconds = seconds)
    }

    /** Two ways to go are waiting for this one. */
    fun DrawScope.drawChoice(helper: NestHelper, seconds: Float) = drawSprite(
        sprite = sprites["star"],
        at = view.place(helper.at) + Offset(x = 17f, y = -24 - abs(sin(seconds * 4)) * 5),
        scale = 0.9f,
    )

    private fun bounce(at: BoardSpot): Float {
        val age = changed[at] ?: return 1f
        return 1 + sin(age * 22) * 0.35f * (1 - age / BOUNCE_SECONDS)
    }

    private fun DrawScope.drawLevel(helper: NestHelper, at: Offset) {
        val dots = helper.built.level
        repeat(dots) { index ->
            val middle = at + Offset(x = (index - (dots - 1) / 2f) * 9, y = 0f)
            drawCircle(color = InkColour, radius = 4.4f, center = middle)
            drawCircle(
                color = if (helper.way == null) StarColour else Color(0xFFFFF3B8),
                radius = 3f,
                center = middle,
            )
        }
    }

    private fun DrawScope.drawSleep(at: Offset, seconds: Float) = repeat(3) { index ->
        val rise = (seconds * 0.7f + index / 3f).mod(1f)
        with(letters) {
            write(
                text = "z",
                at = at + Offset(x = 12 + rise * 12, y = -18 - rise * 26),
                size = 15 + rise * 9,
                colour = Color.White,
                outline = InkColour,
                alpha = 1 - rise,
            )
        }
    }

    private companion object {
        const val BOUNCE_SECONDS = 0.45f
    }
}
