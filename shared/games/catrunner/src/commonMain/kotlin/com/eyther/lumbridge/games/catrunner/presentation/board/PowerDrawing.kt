package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerLeftDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.presentation.theme.colour
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import kotlin.math.sin

private const val BADGE_FIRST = 30f
private const val BADGE_APART = 46f
private const val BADGE_DOWN = 126f
private const val BADGE_SIZE = 16f
private const val ENDS_SOON = 1.6f
private const val WAVES = 3
private const val STREAKS = 9
private const val STREAK_APART = 97f
private val Flames = listOf(Color(0xFFFFE05A), Color(0xFFFF8A3C), Color(0xFFFF4A2B))

/** What a power looks like while it works, and how long it still does. */
internal class PowerDrawing(
    private val sprites: SpriteSheet,
    private val sky: SkyDrawing,
    private val badges: PowerBadge,
) {
    /** The badges under the lives. One that is nearly over blinks. */
    fun DrawScope.drawLeft(powers: List<PowerLeftDomain>, seconds: Float) =
        powers.forEachIndexed { index, power ->
            val blinks = power.left < ENDS_SOON && (seconds * 6).toInt() % 2 == 1
            if (blinks) return@forEachIndexed
            with(badges) {
                draw(
                    power = power.power,
                    at = Offset(x = BADGE_FIRST + index * BADGE_APART, y = BADGE_DOWN),
                    radius = BADGE_SIZE,
                    left = power.left / power.lasts,
                )
            }
        }

    /** @param at the middle of the cat. */
    fun DrawScope.drawBehind(
        run: RoofRun,
        at: Offset,
        area: Rect,
        scale: Float,
        seconds: Float,
    ) {
        if (run.has(PowerDomain.DASH)) drawDash(at, area, scale, seconds)
        if (run.has(PowerDomain.MAGNET)) drawPull(at, scale, seconds)
        if (run.has(PowerDomain.SPRINGS)) {
            for (x in listOf(-12f, 10f)) {
                drawSprite(
                    sprite = sprites["coil"],
                    at = at + Offset(x = x, y = if (run.cat.onRoof) 20f else 24f) * scale,
                    scale = scale,
                )
            }
        }
    }

    fun DrawScope.drawShield(at: Offset, scale: Float, seconds: Float) {
        val radius = (39 + sin(seconds * 5) * 1.5f) * scale
        val middle = at + Offset(x = 4f, y = 0f) * scale
        val colour = PowerDomain.SHIELD.colour
        drawCircle(color = colour, radius = radius, center = middle, alpha = 0.24f)
        drawCircle(
            color = Color.White,
            radius = radius,
            center = middle,
            alpha = 0.85f,
            style = Stroke(width = 2.6f * scale),
        )
        drawCircle(
            color = Color.White,
            radius = 5 * scale,
            center = middle - Offset(x = 17f, y = 21f) * scale,
            alpha = 0.9f,
        )
    }

    // Rings that close in on the cat, the way the fish do.
    private fun DrawScope.drawPull(at: Offset, scale: Float, seconds: Float) =
        repeat(WAVES) { index ->
            val way = 1 - (seconds * 0.9f + index / WAVES.toFloat()) % 1
            drawCircle(
                color = PowerDomain.MAGNET.colour,
                radius = (24 + way * 90) * scale,
                center = at,
                alpha = (1 - way) * 0.8f,
                style = Stroke(width = 3.4f * scale),
            )
        }

    private fun DrawScope.drawDash(at: Offset, area: Rect, scale: Float, seconds: Float) {
        with(sky) {
            drawRays(at, seconds * 170, 700f, PowerDomain.DASH.colour.copy(alpha = 0.26f))
        }
        repeat(STREAKS) { index ->
            val width = area.width + 200
            val x = area.right + 100 - (seconds * (900 + index * 60) + index * 173) % width
            val y = 300f + index * STREAK_APART % 420
            drawLine(
                color = Color.White,
                start = Offset(x = x, y = y),
                end = Offset(x = x + 90, y = y),
                strokeWidth = 2.4f,
                alpha = 0.5f,
            )
        }
        Flames.forEachIndexed { index, colour ->
            val flicker = sin(seconds * 38 + index * 2) * 5
            val size = 15f - index * 3
            drawCircle(
                color = colour,
                radius = (size + flicker * 0.4f) * scale,
                center = at + Offset(x = -20f - index * 17 - flicker, y = 2f) * scale,
                alpha = 0.85f,
            )
        }
    }
}
