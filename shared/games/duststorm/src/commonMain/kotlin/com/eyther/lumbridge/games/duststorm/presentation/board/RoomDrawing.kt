package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import kotlin.math.floor

private const val DECORATION_EVERY = 330f
private const val DECORATED = 0.72f
private const val ROW_SEED = 7919
private const val PLACE_LEFT = 90f

/** A room without walls. The same rug always lies in the same place. */
internal fun DrawScope.drawRoom(night: StormNight, area: Rect, sprites: StormSprites) {
    val left = night.x - HeroPlace.x
    val top = night.y - HeroPlace.y
    drawFloor(area = area, left = left, top = top, sprites = sprites)
    val columns = cells(from = area.left + left, to = area.right + left)
    val rows = cells(from = area.top + top, to = area.bottom + top)
    for (column in columns) {
        for (row in rows) {
            val dice = Dice(seed = column * ROW_SEED + row)
            if (!dice.chance(DECORATED)) continue
            val corner = Offset(
                x = column * DECORATION_EVERY + dice.roll() * PLACE_LEFT - left,
                y = row * DECORATION_EVERY + dice.roll() * PLACE_LEFT - top,
            )
            with(sprites) { draw(sprite = dice.pick(decorations), at = corner) }
        }
    }
}

private fun DrawScope.drawFloor(area: Rect, left: Float, top: Float, sprites: StormSprites) {
    val side = sprites.floor.size.width * StormSprites.PIXEL
    val firstColumn = floor((area.left + left) / side).toInt()
    val lastColumn = floor((area.right + left) / side).toInt()
    val firstRow = floor((area.top + top) / side).toInt()
    val lastRow = floor((area.bottom + top) / side).toInt()
    for (column in firstColumn..lastColumn) {
        for (row in firstRow..lastRow) {
            val corner = Offset(x = column * side - left, y = row * side - top)
            with(sprites) { draw(sprite = floor, at = corner) }
        }
    }
}

// One before, because what lies there can reach into sight.
private fun cells(from: Float, to: Float): IntRange =
    floor(from / DECORATION_EVERY).toInt() - 1..floor(to / DECORATION_EVERY).toInt()
