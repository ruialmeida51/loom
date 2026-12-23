package com.eyther.lumbridge.games.quietcolours.domain.model

/**
 * One shape of a picture, painted over the ones before it.
 *
 * @param colour Which colour of the palette it takes, counting from 1.
 * @param outline An SVG path in picture units.
 */
data class PieceDomain(
    val colour: Int,
    val outline: String,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
)
