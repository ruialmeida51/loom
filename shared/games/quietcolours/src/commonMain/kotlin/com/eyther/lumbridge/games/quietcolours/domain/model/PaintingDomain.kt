package com.eyther.lumbridge.games.quietcolours.domain.model

/** A [picture] someone is colouring, with the pieces done so far in the order they did them. */
data class PaintingDomain(
    val picture: PictureDomain,
    val map: PieceMapDomain,
    val painted: List<Int>,
) {
    private val paintedPieces: Set<Int> = painted.toSet()
    private val open: List<Int> = map.colourable.filter { it !in paintedPieces }

    val pieceCount: Int = map.colourable.size
    val total: Map<Int, Int> = map.colourable.groupingBy(::colourOf).eachCount()
    val left: Map<Int, Int> = open.groupingBy(::colourOf).eachCount()
    val finished: Boolean = open.isEmpty()
    val percent: Int = 100 * (pieceCount - open.size) / pieceCount

    fun colourOf(piece: Int): Int = picture.pieces[piece].colour

    fun isOpen(piece: Int): Boolean = map.spots[piece].colourable && piece !in paintedPieces

    /** The same picture with [piece] coloured, or unchanged when there is nothing to colour. */
    fun paint(piece: Int): PaintingDomain =
        if (isOpen(piece)) copy(painted = painted + piece) else this

    /** The next number with pieces left, starting again from the first after the last. */
    fun nextColour(after: Int = 0): Int? {
        val colours = left.keys.sorted()
        return colours.firstOrNull { it > after } ?: colours.firstOrNull()
    }

    /** The hardest piece of [colour] still to find. */
    fun smallestOpen(colour: Int): Int? =
        open.filter { colourOf(it) == colour }.minByOrNull { map.spots[it].radius }
}
