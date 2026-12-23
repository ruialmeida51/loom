package com.eyther.lumbridge.games.catrunner.domain.model

enum class ObstacleKindDomain(val width: Float, val height: Float) {
    BLOCK(width = 28f, height = 40f),
    POLE(width = 12f, height = 50f),
    LOW(width = 34f, height = 30f),

    // The only one worth landing on.
    PIGEON(width = 22f, height = 18f),
}
