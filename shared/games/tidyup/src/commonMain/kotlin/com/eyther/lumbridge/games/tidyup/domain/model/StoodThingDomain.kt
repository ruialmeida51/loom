package com.eyther.lumbridge.games.tidyup.domain.model

/**
 * One thing in a cupboard.
 *
 * @param home the shelf it belongs on.
 * @param rank its place there when everything is in order.
 * @param of how many belong together.
 * @param look which drawing it gets, with [shade] for its colour. They mean nothing.
 * @param flipped it faces right instead of left.
 * @param tilt how crooked it hangs, in degrees.
 */
data class StoodThingDomain(
    val id: Int,
    val kind: ThingDomain,
    val home: Int,
    val rank: Int,
    val of: Int,
    val look: Int,
    val shade: Int,
    val flipped: Boolean = false,
    val tilt: Float = 0f,
)
