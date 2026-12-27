package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * What stands in the way. Each looks the same in every place.
 *
 * @param under the room below it, for what hangs in the air.
 * @param hurts false for what only looks surprised.
 */
enum class ObstacleKindDomain(
    val width: Float,
    val height: Float,
    val under: Float = 0f,
    val hurts: Boolean = true,
) {
    // A tap gets over it.
    CACTUS(width = 28f, height = 31f),

    // Takes a longer press.
    CHIMNEY(width = 26f, height = 50f),

    // To run under. A jump ends in somebody's sheets.
    WASHING(width = 84f, height = 130f, under = 54f),

    // From the fishmonger, who has plenty.
    CRATE(width = 30f, height = 32f),

    // Soft to land on, and otherwise it just leaves.
    PIGEON(width = 28f, height = 22f, hurts = false),
}
