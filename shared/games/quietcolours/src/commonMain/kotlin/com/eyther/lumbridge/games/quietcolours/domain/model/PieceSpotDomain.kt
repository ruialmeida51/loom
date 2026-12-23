package com.eyther.lumbridge.games.quietcolours.domain.model

/**
 * Where a piece can be seen, in picture units.
 *
 * @param x The roomiest point, where its number goes.
 * @param radius How far the nearest edge is from there. Zero when other pieces cover it whole.
 */
data class PieceSpotDomain(
    val x: Float = 0f,
    val y: Float = 0f,
    val radius: Float = 0f,
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 0f,
    val bottom: Float = 0f,
) {
    // Smaller ones are lost under a finger, so they come coloured already.
    val colourable: Boolean = radius >= SMALLEST_RADIUS

    companion object {
        private const val SMALLEST_RADIUS = 1.6f
    }
}
