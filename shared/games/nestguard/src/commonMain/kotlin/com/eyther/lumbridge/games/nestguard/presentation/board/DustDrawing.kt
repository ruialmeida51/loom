package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteStamps
import com.eyther.lumbridge.games.nestguard.domain.battle.NestFoe
import kotlin.math.abs
import kotlin.math.sin

private const val HOP = 3.5f
private const val FLIES_AT = 13f
private const val BAR_HEIGHT = 4f
private const val HIDDEN_ALPHA = 0.28f
private const val BIGGEST = 1.45f

/** Draws the dust on the path. There can be a lot of it, so each kind is stamped. */
internal class DustDrawing(sprites: SpriteSheet, private val view: BoardView) {
    private val stamps = SpriteStamps(sprites)

    fun DrawScope.draw(foe: NestFoe, seconds: Float) {
        val at = place(foe)
        val step = foe.distance / 11 + foe.side
        val still = foe.stunnedFor > 0
        val hop = if (still) 0f else abs(sin(step)) * HOP
        val lifted = if (foe.dust.flying) FLIES_AT + sin(seconds * 6 + foe.side) * 3 else hop
        if (foe.dust.flying) drawShadow(at)
        // Hits squash it a little, and dust that runs away shakes.
        val hit = foe.flash > 0
        val shake = if (foe.scaredFor > 0) sin(seconds * 50) * 2 else 0f
        with(stamps) {
            stamp(
                name = foe.dust.sprite,
                at = at - Offset(x = shake, y = lifted),
                scale = (if (foe.dust.boss) BIGGEST else 1f) * if (hit) 0.92f else 1f,
                turn = if (still) 0f else sin(step) * 5,
                alpha = if (foe.hidden) HIDDEN_ALPHA else 1f,
                flip = foe.scaredFor > 0,
                tint = if (hit) Color.White else null,
            )
        }
        if (foe.slowFor > 0) drawChill(at = at, size = foe.stats.size)
        if (foe.health < foe.fullHealth && !foe.hidden) {
            drawHealth(foe = foe, at = at - Offset(x = 0f, y = lifted))
        }
    }

    fun place(foe: NestFoe): Offset {
        val ahead = view.place(foe.route.at(foe.distance + 4))
        val behind = view.place(foe.route.at(foe.distance - 4))
        val way = ahead - behind
        val length = way.getDistance().coerceAtLeast(1f)
        val aside = Offset(x = -way.y, y = way.x) / length * foe.side
        return view.place(foe.at) + aside
    }

    private fun DrawScope.drawShadow(at: Offset) = drawOval(
        color = InkColour,
        topLeft = at + Offset(x = -10f, y = 8f),
        size = Size(width = 20f, height = 7f),
        alpha = 0.16f,
    )

    private fun DrawScope.drawChill(at: Offset, size: Float) = drawOval(
        color = LightColour,
        topLeft = at + Offset(x = -size, y = size * 0.72f),
        size = Size(width = size * 2, height = size * 0.7f),
        alpha = 0.55f,
    )

    private fun DrawScope.drawHealth(foe: NestFoe, at: Offset) {
        val width = if (foe.dust.boss) 70f else 24f
        val corner = Offset(
            x = at.x - width / 2,
            y = at.y - if (foe.dust.boss) 58 else (foe.stats.size + 13).toInt(),
        )
        val left = (foe.health / foe.fullHealth).coerceIn(0f, 1f)
        val round = CornerRadius(BAR_HEIGHT / 2)
        drawRoundRect(
            color = InkColour,
            topLeft = corner,
            size = Size(width = width, height = BAR_HEIGHT),
            cornerRadius = round,
        )
        drawRoundRect(
            color = if (foe.dust.boss) Color(0xFFE05A4E) else Color(0xFF6CC070),
            topLeft = corner,
            size = Size(width = width * left, height = BAR_HEIGHT),
            cornerRadius = round,
        )
    }
}
