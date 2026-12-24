package com.eyther.lumbridge.games.quietcolours.domain.model

/**
 * Which piece shows at each point of a picture. Every drawn picture has one in memory, so it keeps
 * where the owner changes instead of every point.
 *
 * @param owners One entry a point, row by row: the piece's index plus one, or [NOBODY].
 * @param pointsPerUnit How many points a picture unit has along each side.
 */
class PieceMapDomain(
    owners: IntArray,
    private val width: Int,
    private val pointsPerUnit: Int,
    val spots: List<PieceSpotDomain>,
) {
    private val pointCount = owners.size
    private val runStarts: IntArray = owners.indices
        .filter { it == 0 || owners[it] != owners[it - 1] }
        .toIntArray()
    private val runOwners = ShortArray(runStarts.size) { owners[runStarts[it]].toShort() }

    val colourable: List<Int> = spots.indices.filter { spots[it].colourable }

    fun pieceAt(x: Float, y: Float): Int? {
        val column = (x * pointsPerUnit).toInt()
        val row = (y * pointsPerUnit).toInt()
        val inside = x >= 0 && y >= 0 && column < width && row < pointCount / width
        if (!inside) return null

        val owner = runOwners[runAt(row * width + column)].toInt()

        return if (owner == NOBODY) null else owner - 1
    }

    /** The last run that starts at [point] or before it. */
    private fun runAt(point: Int): Int {
        var low = 0
        var high = runStarts.lastIndex
        while (low < high) {
            val middle = (low + high + 1) / 2
            if (runStarts[middle] <= point) low = middle else high = middle - 1
        }

        return low
    }

    companion object {
        const val NOBODY = 0
    }
}
