package com.eyther.lumbridge.games.nestguard.domain.model

/** Where a round is played. */
sealed interface PlaceDomain {
    val room: RoomDomain

    data class Level(val level: LevelDomain) : PlaceDomain {
        override val room: RoomDomain get() = level.room
    }

    /** They go up and up. Nobody has seen the top. */
    data object Stairs : PlaceDomain {
        override val room: RoomDomain get() = RoomDomain.STAIRS
    }
}
