package com.eyther.lumbridge.games.catrunner.domain.model.level

/** Where a level has got to. */
enum class RunPhaseDomain {
    // Waits for the first press, beside a sleeping fishmonger.
    READY,

    // Jumps at what it came for.
    GRABBING,
    RUNNING,

    // Caught or fallen. It goes on from the last lantern by itself.
    LOST,

    // On the long jump home.
    ESCAPING,
    COMING_HOME,
    HOME,
    ;

    // Nobody can catch it any more.
    val gotAway: Boolean get() = this == ESCAPING || this == COMING_HOME || this == HOME
}
