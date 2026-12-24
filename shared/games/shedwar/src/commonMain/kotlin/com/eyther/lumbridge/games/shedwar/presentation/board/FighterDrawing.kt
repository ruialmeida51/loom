package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.shedwar.domain.battle.Fighter
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain

private const val FEET = 23f
private const val SCALE = 1.1f
private const val BAR = 28f
private const val LUNGE = 12f
private const val RECOIL = 9f

internal class FighterDrawing(private val sprites: SpriteSheet) {

    fun DrawScope.draw(fighter: Fighter, motion: FighterMotion, hurrying: Boolean) {
        val at = motion.at
        val x = at + (motion.reach * LUNGE - motion.knocked * RECOIL) * fighter.ahead
        val ground = Garden.GROUND + motion.depth
        val big = fighter.kind.role == RoleDomain.BIG
        drawOval(
            color = fighter.side.colour.copy(alpha = 0.55f),
            topLeft = Offset(x = at - if (big) 26 else 17, y = ground - 4),
            size = Size(width = if (big) 52f else 34f, height = 9f),
        )
        if (hurrying) drawRush(fighter = fighter, at = at, ground = ground)
        val backwards = fighter.frightened
        drawSprite(
            sprite = sprites[fighter.kind.sprite],
            at = Offset(x = x, y = ground - FEET * SCALE - motion.hop),
            scale = SCALE,
            turn = motion.lean + (motion.reach * 18 - motion.knocked * 16) * fighter.ahead,
            flip = (fighter.ahead < 0) != backwards,
            tint = if (motion.struck) Color.White else null,
        )
        val part = fighter.life / fighter.mostLife
        if (part < 1) {
            drawLife(at = Offset(x = x, y = ground - if (big) 84 else 62), part, fighter.side)
        }
    }

    private fun DrawScope.drawRush(fighter: Fighter, at: Float, ground: Float) {
        for (line in 0 until 3) {
            val y = ground - 12 - line * 13
            val from = at - fighter.ahead * 20
            drawLine(
                color = Color.White.copy(alpha = 0.8f),
                start = Offset(x = from, y = y),
                end = Offset(x = from - fighter.ahead * (16 + line % 2 * 10), y = y),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round,
            )
        }
    }

    private fun DrawScope.drawLife(at: Offset, part: Float, side: SideDomain) {
        drawRoundRect(
            color = Ink,
            topLeft = at - Offset(x = BAR / 2 + 1.5f, y = 1.5f),
            size = Size(width = BAR + 3, height = 7f),
            cornerRadius = CornerRadius(3.5f),
        )
        drawRoundRect(
            color = side.colour,
            topLeft = at - Offset(x = BAR / 2, y = 0f),
            size = Size(width = (BAR * part).coerceAtLeast(3f), height = 4f),
            cornerRadius = CornerRadius(2f),
        )
    }
}
