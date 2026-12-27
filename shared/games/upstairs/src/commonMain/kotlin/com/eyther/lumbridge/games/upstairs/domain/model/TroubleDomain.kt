package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * How much trouble the house makes. Each of them comes on top of all those before it, and opens
 * for a hero who got to the top with the one before.
 */
enum class TroubleDomain {
    NONE,

    /** The first stair of a floor pays nothing. */
    STINGY,

    /** The stairs ask for more. */
    STEEP,

    /** Some charms are stuck. */
    STICKY,

    /** One swap less. */
    TIRED,

    /** The stairs ask for even more. */
    STEEPER,

    /** Some charms fade. */
    FADING,

    /** Some charms are only for rent. */
    RENT,
}
