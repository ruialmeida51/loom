package com.eyther.lumbridge.games.nestguard.domain.battle

/**
 * Bristles across the path that hold up whatever walks.
 *
 * @param at where it stands, and [along] how far that is on each way that passes it.
 */
class NestDoorstop internal constructor(
    val at: BoardSpot,
    val along: Map<NestRoute, Float>,
    val fullStrength: Float,
) {
    var strength: Float = fullStrength
        internal set

    // Until it is up again.
    var backIn: Float = 0f
        internal set

    val up: Boolean get() = backIn <= 0
}
