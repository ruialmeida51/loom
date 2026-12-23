package com.eyther.lumbridge.games.nestguard.domain.model

/** What the rooms give back. One hero wears each thing at a time. */
enum class GearDomain(val slot: GearSlotDomain, val room: RoomDomain, val wave: Int) {
    THIMBLE(slot = GearSlotDomain.HEAD, room = RoomDomain.KITCHEN, wave = 5),
    COSY(slot = GearSlotDomain.HEAD, room = RoomDomain.KITCHEN, wave = 10),
    BELL(slot = GearSlotDomain.CHARM, room = RoomDomain.LIVING_ROOM, wave = 5),
    BOW(slot = GearSlotDomain.CHARM, room = RoomDomain.LIVING_ROOM, wave = 10),
    CROWN(slot = GearSlotDomain.HEAD, room = RoomDomain.ATTIC, wave = 5),
    SOCK(slot = GearSlotDomain.CHARM, room = RoomDomain.ATTIC, wave = 8),
    NIGHTCAP(slot = GearSlotDomain.HEAD, room = RoomDomain.ATTIC, wave = 10),
}
