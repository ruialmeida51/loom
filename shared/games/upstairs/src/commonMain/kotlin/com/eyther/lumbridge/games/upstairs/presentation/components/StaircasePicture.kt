package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.Paper
import com.eyther.lumbridge.games.upstairs.presentation.board.RoomDrawing
import com.eyther.lumbridge.games.upstairs.presentation.board.picture

private val StairsArea = PlayArea(top = 0f, bottom = 170f)
private const val STEPS = 10

/** The hero at the bottom of the stairs, and something waiting further up. */
@Composable
internal fun StaircasePicture(
    hero: HeroDomain,
    floor: Int,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
) {
    val room = remember(floor, sprites) { RoomDrawing(floor = floor, sprites = sprites) }
    BoardPicture(modifier = modifier, playArea = StairsArea) { area ->
        translate(top = -80f) { with(room) { draw(area.translate(Offset(x = 0f, y = 80f))) } }
        drawRect(
            color = Color(0xFF050A0C),
            topLeft = area.topLeft,
            size = area.size,
            alpha = 0.3f,
        )
        drawSteps(area)
        drawWatcher(Offset(x = 352f, y = 22f))
        drawSprite(
            sprite = sprites[hero.picture.sprite],
            at = Offset(x = 78f, y = 116f),
            scale = 1.6f,
        )
    }
}

internal fun DrawScope.drawSteps(area: Rect) {
    for (step in 0 until STEPS) {
        val corner = Offset(x = 128f + step * 27, y = 152f - step * 14)
        val size = Size(width = area.right - corner.x, height = area.bottom - corner.y)
        drawRect(
            color = if (step % 2 == 0) Color(0xFF3A2220) else Color(0xFF4A2A25),
            topLeft = corner,
            size = size,
        )
        drawRect(
            color = Paper.copy(alpha = 0.16f),
            topLeft = corner,
            size = size.copy(height = 3f),
        )
    }
}

internal fun DrawScope.drawWatcher(at: Offset) {
    drawOval(
        color = Color(0xB3040A0C),
        topLeft = at - Offset(x = 30f, y = 44f),
        size = Size(width = 60f, height = 76f),
    )
    for (side in listOf(-9f, 9f)) {
        drawOval(
            color = Gold,
            topLeft = at + Offset(x = side - 5, y = -9f),
            size = Size(width = 10f, height = 14f),
        )
    }
}
