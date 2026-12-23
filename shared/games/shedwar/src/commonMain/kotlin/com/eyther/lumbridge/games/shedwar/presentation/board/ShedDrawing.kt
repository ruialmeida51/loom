package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedSide
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import kotlin.math.sin

private const val SHAKES = 3.5f
private const val FALLS = 1.4f
private const val PLANK = 46f

/** A shed, who looks out of its window and the shelf with its turrets. */
internal class ShedDrawing(private val sprites: SpriteSheet) {

    /**
     * @param shaken from 1 just after a hit down to 0.
     * @param fallen from 0 while it stands up to 1.
     */
    fun DrawScope.draw(shed: ShedSide, shaken: Float, fallen: Float, seconds: Float) {
        val yours = shed.side == SideDomain.YOU
        val at = Garden.shed(shed.side) +
            Offset(x = sin(seconds * 60) * SHAKES * shaken, y = fallen * 120)
        val turn = if (yours) -fallen * 24 else fallen * 24
        drawShelf(shed = shed, down = fallen * 160)
        drawSprite(
            sprite = sprites[shed.age.shed],
            at = at,
            scale = Garden.SHED_SCALE,
            turn = turn,
            flip = !yours,
        )
        if (fallen > 0) return
        val window = Offset(x = if (yours) -26f else 26f, y = 12f + sin(seconds * 2) * 1.5f)
        drawSprite(
            sprite = sprites[if (yours) "bram" else "gnome"],
            at = at + window,
            scale = if (yours) 0.5f else 0.62f,
            flip = !yours,
        )
    }

    private fun DrawScope.drawShelf(shed: ShedSide, down: Float) {
        if (down > FALLS * 100) return
        val yours = shed.side == SideDomain.YOU
        val top = Garden.turret(side = shed.side, place = shed.places - 1)
        if (shed.places > 1 || shed.turrets.isNotEmpty()) {
            drawLine(
                color = Color(0xFF6B4A32),
                start = Offset(x = top.x, y = top.y + 14 + down),
                end = Offset(x = top.x, y = Garden.SHED_Y + down),
                strokeWidth = 7f,
            )
        }
        for (place in 0 until shed.places) {
            val at = Garden.turret(side = shed.side, place = place) + Offset(x = 0f, y = down)
            val turret = shed.turrets.getOrNull(place)
            if (turret == null && shed.places == 1) return
            drawRoundRect(
                color = Color(0xFF8A5A3A),
                topLeft = at + Offset(x = -PLANK / 2, y = 13f),
                size = Size(width = PLANK, height = 6f),
                cornerRadius = CornerRadius(2f),
            )
            if (turret != null) {
                drawSprite(sprite = sprites[turret.age.turret], at = at, flip = !yours)
            }
        }
    }
}
