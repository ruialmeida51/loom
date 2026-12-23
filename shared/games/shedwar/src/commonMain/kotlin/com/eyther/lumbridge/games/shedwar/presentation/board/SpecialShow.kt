package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SpecialDomain
import kotlin.math.PI
import kotlin.math.sin

private const val SECONDS = 1.7f
private const val ROCKS = 11
private const val GHOSTS = 6

/** What a special looks like while it happens, on top of what it does to everybody. */
internal class SpecialShow(private val special: SpecialDomain, private val by: SideDomain) {
    private var part = 0f

    val done: Boolean get() = part >= 1

    fun onFrame(seconds: Float) {
        part += seconds / SECONDS
    }

    fun DrawScope.draw(sprites: SpriteSheet, view: Rect) {
        when (special) {
            SpecialDomain.BOULDERS -> drawRocks(sprites)
            SpecialDomain.MIDNIGHT -> drawGhosts(sprites = sprites, view = view)
            SpecialDomain.TEA_BREAK, SpecialDomain.TURBO, SpecialDomain.ABDUCTION -> {
                val colour = when (special) {
                    SpecialDomain.TEA_BREAK -> Color(0xFFBDEBA8)
                    SpecialDomain.TURBO -> Color(0xFFFFE27A)
                    else -> Color(0xFFD8FFE0)
                }
                drawRect(
                    color = colour,
                    topLeft = view.topLeft,
                    size = view.size,
                    alpha = 0.35f * (1 - part),
                )
            }
        }
    }

    private fun DrawScope.drawRocks(sprites: SpriteSheet) {
        for (rock in 0 until ROCKS) {
            val fall = (part * 2 - rock * 7 % ROCKS / ROCKS.toFloat()).coerceIn(0f, 1f)
            if (fall == 0f || fall == 1f) continue
            val along = 60f + rock * 46
            val x = if (by == SideDomain.YOU) Garden.WIDTH - along else along
            drawSprite(
                sprite = sprites["boulder"],
                at = Offset(x = x, y = -60 + fall * fall * (Garden.GROUND + 40)),
                scale = 0.8f + rock % 3 * 0.25f,
                turn = fall * 260,
            )
        }
    }

    private fun DrawScope.drawGhosts(sprites: SpriteSheet, view: Rect) {
        val dark = sin(part * PI.toFloat())
        drawRect(
            color = Color(0xFF14102C),
            topLeft = view.topLeft,
            size = view.size,
            alpha = 0.62f * dark,
        )
        for (ghost in 0 until GHOSTS) {
            val along = part * 1.5f - ghost * 0.09f
            val x = if (by == SideDomain.YOU) {
                view.left - 40 + along * view.width
            } else {
                view.right + 40 - along * view.width
            }
            drawSprite(
                sprite = sprites["haunt_quick"],
                at = Offset(x = x, y = 90f + ghost * 38 + sin(part * 14 + ghost) * 12),
                scale = 1.7f,
                alpha = 0.75f * dark,
                flip = by != SideDomain.YOU,
            )
        }
    }
}
