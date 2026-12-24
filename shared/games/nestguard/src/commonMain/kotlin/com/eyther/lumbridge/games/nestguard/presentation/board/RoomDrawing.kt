package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.board.StillPicture
import com.eyther.lumbridge.games.nestguard.domain.battle.NestMap
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import kotlin.math.floor

private const val TILE = 48.75f
private const val PLANK = 34f
private const val PLANK_LENGTH = 190f

/** One room with its path. */
internal class RoomDrawing(private val room: RoomDomain, map: NestMap, view: BoardView) {
    private val colours = room.colours
    private val road = RoadDrawing(map = map, view = view, colours = colours)
    private val picture = StillPicture()

    /** @param margin how far the board can shake. */
    fun DrawScope.draw(area: Rect, margin: Float) = with(picture) {
        draw(area = area, key = null, margin = margin) { paint(area.inflate(margin)) }
    }

    private fun DrawScope.paint(area: Rect) {
        drawRect(color = colours.floor, topLeft = area.topLeft, size = area.size)
        if (room == RoomDomain.KITCHEN) {
            drawPath(path = tiles(area), color = colours.pattern)
        } else {
            drawPath(path = planks(area), color = colours.pattern, style = Stroke(width = 2.5f))
        }
        with(road) { draw() }
    }

    private fun tiles(area: Rect) = Path().apply {
        val columns = floor(area.left / TILE).toInt()..(area.right / TILE).toInt()
        val rows = floor(area.top / TILE).toInt()..(area.bottom / TILE).toInt()
        for (row in rows) {
            for (column in columns) {
                if ((row + column).mod(2) == 0) continue
                addRect(
                    Rect(
                        offset = Offset(x = column * TILE, y = row * TILE),
                        size = Size(width = TILE, height = TILE),
                    ),
                )
            }
        }
    }

    private fun planks(area: Rect) = Path().apply {
        for (row in floor(area.top / PLANK).toInt()..(area.bottom / PLANK).toInt()) {
            val top = row * PLANK
            moveTo(x = area.left, y = top)
            lineTo(x = area.right, y = top)
            var across = floor(area.left / PLANK_LENGTH) * PLANK_LENGTH + row.mod(3) * PLANK * 2
            while (across < area.right) {
                moveTo(x = across, y = top)
                lineTo(x = across, y = top + PLANK)
                across += PLANK_LENGTH
            }
        }
    }
}
