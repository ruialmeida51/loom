package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.nestguard.domain.battle.NestMap
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRoute

internal const val ROAD_WIDTH = 40f
private const val EDGE_WIDTH = 47f

// The path goes on past the edge of the board, for screens that show more of the room.
private const val FURTHER = 600f

/** Every way through a room as one path. Edges go first, so that ways run into each other. */
internal class RoadDrawing(map: NestMap, view: BoardView, private val colours: RoomColours) {
    private val road = Path().apply {
        for (route in map.routes) follow(route = route, view = view)
    }

    fun DrawScope.draw() {
        drawPath(path = road, color = colours.edge, style = stroke(EDGE_WIDTH))
        drawPath(path = road, color = colours.road, style = stroke(ROAD_WIDTH))
    }

    private fun stroke(width: Float) =
        Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    private fun Path.follow(route: NestRoute, view: BoardView) {
        val corners = route.corners.map(view::place)
        val (first, second) = corners
        val back = (first - second) / (first - second).getDistance()
        val outside = first + back * FURTHER
        moveTo(x = outside.x, y = outside.y)
        for ((before, corner, after) in corners.windowed(3)) {
            val start = towards(from = corner, to = before)
            val end = towards(from = corner, to = after)
            lineTo(x = start.x, y = start.y)
            quadraticTo(x1 = corner.x, y1 = corner.y, x2 = end.x, y2 = end.y)
        }
        lineTo(x = corners.last().x, y = corners.last().y)
    }

    private fun towards(from: Offset, to: Offset): Offset {
        val way = to - from
        return from + way * (NestRoute.CORNER / way.getDistance()).coerceAtMost(0.5f)
    }
}
