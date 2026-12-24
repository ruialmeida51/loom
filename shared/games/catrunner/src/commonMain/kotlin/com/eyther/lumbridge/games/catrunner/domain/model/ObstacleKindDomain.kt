package com.eyther.lumbridge.games.catrunner.domain.model

/** @param under the room below it, for what hangs in the air. */
enum class ObstacleKindDomain(val width: Float, val height: Float, val under: Float = 0f) {
    BLOCK(width = 28f, height = 40f),
    POLE(width = 12f, height = 50f),
    LOW(width = 34f, height = 30f),

    // The only one worth landing on.
    PIGEON(width = 22f, height = 18f),

    // To run under. A jump ends in somebody's sheets.
    WASHING(width = 84f, height = 116f, under = 54f),

    // From the fishmonger, who has plenty.
    THROWN(width = 30f, height = 32f),
}
