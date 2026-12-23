package com.eyther.lumbridge.games.quietcolours.domain

import com.eyther.lumbridge.games.quietcolours.domain.model.PieceMapDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceSpotDomain
import kotlin.math.max
import kotlin.math.min

/**
 * Finds where every piece shows and where its number fits best.
 *
 * Each point learns how far it is from the edge of its piece in two passes, once looking up and
 * left and once looking down and right. The farthest one is the roomiest.
 */
internal class PieceMapMaker(
    private val owners: IntArray,
    private val width: Int,
    private val pointsPerUnit: Int,
    private val pieceCount: Int,
) {
    private val height = owners.size / width
    private val distances = IntArray(owners.size)
    private val roomiest = IntArray(pieceCount) { -1 }
    private val left = IntArray(pieceCount) { width }
    private val top = IntArray(pieceCount) { height }
    private val right = IntArray(pieceCount)
    private val bottom = IntArray(pieceCount)

    fun make(): PieceMapDomain {
        for (row in 1 until height - 1)
            for (column in 1 until width - 1)
                measure(row * width + column, -1, -width, -width - 1, -width + 1)
        for (row in height - 2 downTo 1)
            for (column in width - 2 downTo 1) {
                val point = row * width + column
                measure(point, 1, width, width + 1, width - 1)
                remember(point = point, column = column, row = row)
            }

        return PieceMapDomain(
            // Kept for a while, so in half the space.
            owners = ShortArray(owners.size) { owners[it].toShort() },
            width = width,
            pointsPerUnit = pointsPerUnit,
            spots = (0 until pieceCount).map(::spot),
        )
    }

    private fun measure(point: Int, vararg neighbours: Int) {
        val owner = owners[point]
        if (owner == PieceMapDomain.NOBODY) return
        var nearest = Int.MAX_VALUE
        for (offset in neighbours) {
            val neighbour = point + offset
            nearest = min(nearest, if (owners[neighbour] == owner) distances[neighbour] else 0)
        }
        val seen = distances[point]
        distances[point] = if (seen == 0) nearest + 1 else min(seen, nearest + 1)
    }

    private fun remember(point: Int, column: Int, row: Int) {
        val piece = owners[point] - 1
        if (piece < 0) return
        val best = roomiest[piece]
        if (best < 0 || distances[point] > distances[best]) roomiest[piece] = point
        left[piece] = min(left[piece], column)
        right[piece] = max(right[piece], column)
        top[piece] = min(top[piece], row)
        bottom[piece] = max(bottom[piece], row)
    }

    private fun spot(piece: Int): PieceSpotDomain {
        val point = roomiest[piece]
        if (point < 0) return PieceSpotDomain()

        return PieceSpotDomain(
            x = units(point % width),
            y = units(point / width),
            radius = units(distances[point]),
            left = units(left[piece]) - EDGE,
            top = units(top[piece]) - EDGE,
            right = units(right[piece]) + EDGE,
            bottom = units(bottom[piece]) + EDGE,
        )
    }

    private fun units(points: Int): Float = points.toFloat() / pointsPerUnit

    private companion object {
        // Room for the outline drawn around a piece.
        const val EDGE = 2f
    }
}
