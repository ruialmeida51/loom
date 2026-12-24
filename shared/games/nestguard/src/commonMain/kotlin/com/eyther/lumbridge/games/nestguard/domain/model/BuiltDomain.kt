package com.eyther.lumbridge.games.nestguard.domain.model

/**
 * A helper that stands on a spot.
 *
 * @param spot counts along the spots of the map, from 0.
 * @param way null until it is at the top.
 * @param paid everything it cost so far, which is what selling is worked out from.
 */
data class BuiltDomain(
    val spot: Int,
    val helper: HelperDomain,
    val level: Int = 1,
    val way: WayDomain? = null,
    val paid: Int = 0,
)
