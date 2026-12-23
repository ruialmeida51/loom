package com.eyther.lumbridge.games.quietcolours.domain.model

/**
 * Which piece shows at each point of a picture.
 *
 * @param owners One entry a point, row by row: the piece's index plus one, or [NOBODY].
 * @param pointsPerUnit How many points a picture unit has along each side.
 */
class PieceMapDomain(
    private val owners: ShortArray,
    private val width: Int,
    private val pointsPerUnit: Int,
    val spots: List<PieceSpotDomain>,
) {
    val colourable: List<Int> = spots.indices.filter { spots[it].colourable }

    fun pieceAt(x: Float, y: Float): Int? {
        val column = (x * pointsPerUnit).toInt()
        val row = (y * pointsPerUnit).toInt()
        val inside = x >= 0 && y >= 0 && column < width && row < owners.size / width
        if (!inside) return null

        val owner = owners[row * width + column].toInt()

        return if (owner == NOBODY) null else owner - 1
    }

    companion object {
        const val NOBODY = 0
    }
}
