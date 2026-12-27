package com.eyther.lumbridge.games.duststorm.domain.model

/** A bad idea changes how a whole night works. There are three to have in one night. */
enum class StormIdeaDomain {
    /** Whatever is cleared bursts now and then, and takes others with it. */
    LEFTOVERS,

    /** Lucky hits come more often and count three times. */
    FULL_MOON,

    /** One more of everything, but slower. */
    BIG_HANDS,

    /** Whatever stays, stays twice as long. */
    SLOW_COOKING,

    /** Standing still makes everything fire much faster. */
    DEEP_BREATH,

    /** Walking makes everything hit harder. */
    RESTLESS,

    /** Every new level pulls in all the crumbs. */
    MAGNETIC,

    /** Half the life, and much harder hits. */
    THIN_SKIN,

    /** Whoever hits the hero gets it back, with everybody around. */
    PETTY,

    /** Chests hold one thing more. */
    HOARDER,

    /** Everything reaches much further. */
    WIDE_LOAD,

    /** Buttons count double, and each one heals a little. */
    EARLY_BIRD,
}
