package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRoad
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain

private const val WALL_BOTTOM = 114f
private const val TILE = NestRoad.TILE
private const val PLANK = 27f
private const val PLANK_LENGTH = 150f
private const val ROAD_WIDTH = 39f
private const val EDGE_WIDTH = 45f
private val RugMiddle = Offset(x = 195f, y = 400f)

/** One room with its path. It only changes with the layout, so the path is worked out once. */
internal class RoomDrawing(
    private val room: RoomDomain,
    private val colours: RoomColours,
    road: NestRoad,
) {
    private val corners = road.corners
    private val path = Path().apply {
        moveTo(x = corners.first().x, y = corners.first().y)
        for (corner in corners.drop(1)) lineTo(x = corner.x, y = corner.y)
    }
    val end: Offset = Offset(x = corners.last().x, y = corners.last().y)

    fun DrawScope.draw(area: Rect, sprites: SpriteSheet) {
        drawRect(color = colours.floor, topLeft = area.topLeft, size = area.size)
        if (room == RoomDomain.KITCHEN) drawTiles(area) else drawPlanks(area)
        if (room == RoomDomain.LIVING_ROOM) drawRug()
        drawRoad()
        drawWall(area)
        drawSprite(sprite = sprites["door"], at = Offset(x = corners.first().x, y = WALL_BOTTOM))
    }

    private fun DrawScope.drawTiles(area: Rect) {
        val columns = ((area.left - NestRoad.LEFT) / TILE).toInt() - 1..(area.right / TILE).toInt()
        val rows = 0..((area.bottom - NestRoad.TOP) / TILE).toInt()
        for (row in rows) {
            for (column in columns) {
                if ((row + column) % 2 == 0) continue
                drawRect(
                    color = colours.pattern,
                    topLeft = Offset(
                        x = NestRoad.LEFT + column * TILE,
                        y = NestRoad.TOP + row * TILE,
                    ),
                    size = Size(width = TILE, height = TILE),
                )
            }
        }
    }

    private fun DrawScope.drawPlanks(area: Rect) {
        val rows = ((area.bottom - WALL_BOTTOM) / PLANK).toInt()
        for (row in 0..rows) {
            val top = NestRoad.TOP + row * PLANK
            drawJoint(from = Offset(x = area.left, y = top), to = Offset(x = area.right, y = top))
            var across = area.left + if (row % 2 == 0) PLANK_LENGTH else PLANK_LENGTH / 2
            while (across < area.right) {
                drawJoint(
                    from = Offset(x = across, y = top),
                    to = Offset(x = across, y = top + PLANK),
                )
                across += PLANK_LENGTH
            }
        }
    }

    private fun DrawScope.drawJoint(from: Offset, to: Offset) =
        drawLine(color = colours.pattern, start = from, end = to, strokeWidth = 2f)

    private fun DrawScope.drawRug() {
        drawOval(
            color = Color(0xFF6FA8A0),
            topLeft = RugMiddle - Offset(x = 176f, y = 220f),
            size = Size(width = 352f, height = 440f),
            alpha = 0.28f,
        )
        drawOval(
            color = Color.White,
            topLeft = RugMiddle - Offset(x = 160f, y = 204f),
            size = Size(width = 320f, height = 408f),
            alpha = 0.55f,
            style = Stroke(width = 5f),
        )
    }

    private fun DrawScope.drawRoad() {
        drawPath(path = path, color = colours.edge, style = roadStroke(EDGE_WIDTH))
        drawPath(path = path, color = colours.road, style = roadStroke(ROAD_WIDTH))
        drawPath(
            path = path,
            color = colours.edge,
            style = Stroke(
                width = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 9f)),
            ),
        )
    }

    private fun roadStroke(width: Float) =
        Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    private fun DrawScope.drawWall(area: Rect) {
        drawRect(
            color = colours.wall,
            topLeft = area.topLeft,
            size = Size(width = area.width, height = WALL_BOTTOM - area.top),
        )
        drawRect(
            color = colours.skirting,
            topLeft = Offset(x = area.left, y = WALL_BOTTOM - 8),
            size = Size(width = area.width, height = 9f),
        )
        drawRect(
            color = InkColour,
            topLeft = Offset(x = area.left, y = WALL_BOTTOM + 1),
            size = Size(width = area.width, height = 4f),
            alpha = 0.12f,
        )
    }
}
