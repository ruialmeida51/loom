package com.eyther.lumbridge.games.catrunner.domain.model.level

/**
 * What stands on a roof or hangs over it.
 *
 * @param halfWidth how far to each side it hurts. Zero when it never does.
 * @param tall how high it is.
 */
enum class ThingKindDomain(val halfWidth: Float = 0f, val tall: Float = 0f) {
    FISH,

    // Two or three in a level, each off the easy way.
    SECRET,
    POWER,
    POT,

    // Throws the cat up when it lands on one.
    PIGEON,

    // A tap gets over it.
    CACTUS(halfWidth = 7f, tall = 22f),

    // Takes a longer press.
    CHIMNEY(halfWidth = 7f, tall = 32f),

    // To slide under.
    WASHING(halfWidth = 21f, tall = 74f),

    // Thrown by the fishmonger just before the cat is there.
    CRATE(halfWidth = 9f, tall = 21f),
    ;

    val hurts: Boolean get() = halfWidth > 0
}
