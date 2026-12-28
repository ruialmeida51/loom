package com.eyther.lumbridge.games.catrunner.domain.model.level

/**
 * Something to stand on.
 *
 * @param height of its top above the street.
 * @param look which of the drawings of a house it is.
 */
data class StandDomain(
    val kind: StandKindDomain,
    val x: Float,
    val end: Float,
    val height: Float,
    val look: Int = 0,
) {
    val width: Float get() = end - x

    fun isUnder(x: Float): Boolean = x > this.x && x < end
}
