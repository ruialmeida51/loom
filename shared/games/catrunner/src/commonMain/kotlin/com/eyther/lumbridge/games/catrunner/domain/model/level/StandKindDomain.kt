package com.eyther.lumbridge.games.catrunner.domain.model.level

/** What there is to stand on. */
enum class StandKindDomain {
    HOUSE,

    // Throws the cat up, and higher after a slam.
    AWNING,

    // From below the cat goes past it, from above it lands on it.
    LEDGE,

    // A ledge that a slam goes through.
    PLANKS,
}
