package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain
import kotlin.math.floor
import kotlin.math.hypot

/** The path of one layout and the tiles beside it. */
class NestRoad(layout: NestLayout) {
    val corners: List<BoardSpot> = layout.corners.map(::middle)
    private val sides: List<Float> = corners.zipWithNext { from, to ->
        hypot(to.x - from.x, to.y - from.y)
    }
    val length: Float = sides.sum()
    private val tiles: Set<SpotDomain> = layout.corners.zipWithNext { from, to ->
        tilesBetween(from = from, to = to)
    }.flatten().toSet()

    /** The place [distance] board units along the path. */
    fun at(distance: Float): BoardSpot {
        var left = distance
        for ((index, side) in sides.withIndex()) {
            if (left <= side || index == sides.lastIndex) {
                val part = (left / side).coerceAtMost(1f)
                val from = corners[index]
                val to = corners[index + 1]
                return BoardSpot(
                    x = from.x + (to.x - from.x) * part,
                    y = from.y + (to.y - from.y) * part,
                )
            }
            left -= side
        }
        return corners.last()
    }

    /** Whether a hero may stand on [spot]. */
    fun isBeside(spot: SpotDomain): Boolean =
        spot.column in 0 until COLUMNS && spot.row in 0 until ROWS && spot !in tiles

    private fun tilesBetween(from: SpotDomain, to: SpotDomain): List<SpotDomain> {
        val columns = minOf(from.column, to.column)..maxOf(from.column, to.column)
        val rows = minOf(from.row, to.row)..maxOf(from.row, to.row)
        return columns.flatMap { column -> rows.map { SpotDomain(column = column, row = it) } }
    }

    companion object {
        const val TILE = 54f
        const val COLUMNS = 7
        const val ROWS = 10
        const val LEFT = 6f
        const val TOP = 128f

        // Where dust steps out of the door, along the path.
        const val DOOR = 118f

        // Sweeping never pushes dust back through the door.
        const val DOORSTEP = 112f

        fun middle(spot: SpotDomain): BoardSpot = BoardSpot(
            x = LEFT + spot.column * TILE + TILE / 2,
            y = TOP + spot.row * TILE + TILE / 2,
        )

        fun tileAt(spot: BoardSpot): SpotDomain = SpotDomain(
            column = floor((spot.x - LEFT) / TILE).toInt(),
            row = floor((spot.y - TOP) / TILE).toInt(),
        )
    }
}
