package com.eyther.lumbridge.games.nestguard.domain.model

/** The story, a few lines at a time between the levels, in the [room] it happens in. */
enum class StorySceneDomain(val room: RoomDomain) {
    OPENING(RoomDomain.KITCHEN),
    KITCHEN_BOSS(RoomDomain.KITCHEN),
    KITCHEN_CLEAN(RoomDomain.KITCHEN),
    LIVING_ROOM_START(RoomDomain.LIVING_ROOM),
    LIVING_ROOM_BOSS(RoomDomain.LIVING_ROOM),
    LIVING_ROOM_CLEAN(RoomDomain.LIVING_ROOM),
    ATTIC_START(RoomDomain.ATTIC),
    ATTIC_BOSS(RoomDomain.ATTIC),
    ATTIC_CLEAN(RoomDomain.ATTIC),
    STAIRS(RoomDomain.ATTIC),
}
