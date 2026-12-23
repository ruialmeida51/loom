package com.eyther.lumbridge.games.nestguard.domain.model

/** What a clean room lets you mend. Each room offers two and you choose one. */
enum class HouseFixDomain(val room: RoomDomain) {
    JAR(RoomDomain.KITCHEN),
    FLOOR(RoomDomain.KITCHEN),
    RADIATOR(RoomDomain.LIVING_ROOM),
    CUSHION(RoomDomain.LIVING_ROOM),
    WINDOW(RoomDomain.ATTIC),
    PHOTOS(RoomDomain.ATTIC),
}
