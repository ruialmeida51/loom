package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain

/**
 * One piece of dust on its way.
 *
 * @param wave it came with, from 0.
 * @param toughness how many times the usual health it has.
 * @param side how far beside the middle of the path it walks.
 */
class NestFoe(
    val dust: DustDomain,
    val stats: DustStats,
    val route: NestRoute,
    val wave: Int,
    val toughness: Float,
    val side: Float,
    distance: Float = 0f,
) {
    val fullHealth: Float = stats.health * toughness

    var distance: Float = distance
        internal set
    var health: Float = fullHealth
        internal set
    var at: BoardSpot = route.at(distance)
        internal set
    var age: Float = 0f
        internal set

    // What is left of its speed, and for how long.
    var slow: Float = 1f
        internal set
    var slowFor: Float = 0f
        internal set
    var stunnedFor: Float = 0f
        internal set
    var scaredFor: Float = 0f
        internal set
    var shownFor: Float = 0f
        internal set

    // Just hit, for the drawing.
    var flash: Float = 0f
        internal set

    // Until the next trick of a boss or a nurse, and how long it lasts.
    var trickIn: Float = FIRST_TRICK
        internal set
    var trickFor: Float = 0f
        internal set
    internal var shed: Int = 0
    internal var pushes: Int = 0
    internal var heldFor: Float = 0f

    val gone: Boolean get() = health <= 0

    // Nobody can aim at what they cannot see.
    val hidden: Boolean get() = dust.hiding && shownFor <= 0

    val left: Float get() = route.length - distance

    private companion object {
        const val FIRST_TRICK = 3f
    }
}
