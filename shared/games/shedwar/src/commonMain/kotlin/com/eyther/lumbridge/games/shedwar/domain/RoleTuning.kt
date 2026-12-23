package com.eyther.lumbridge.games.shedwar.domain

/**
 * One kind of fighter in the first age.
 *
 * @param seconds between two hits.
 * @param training how long it takes before one comes out of the door.
 */
internal data class RoleTuning(
    val cost: Int,
    val life: Float,
    val hit: Float,
    val seconds: Float,
    val range: Float,
    val speed: Float,
    val training: Float,
)
