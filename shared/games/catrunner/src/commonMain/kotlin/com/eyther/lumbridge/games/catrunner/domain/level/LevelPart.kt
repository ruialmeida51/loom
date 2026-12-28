package com.eyther.lumbridge.games.catrunner.domain.level

/** What a level is put together from. */
internal sealed interface LevelPart {
    data class Roofs(val piece: LevelPiece) : LevelPart

    // Where the cat goes on after it was caught.
    data object Lantern : LevelPart

    // From here on the fishmonger throws things.
    data object ChaseStarts : LevelPart
}
