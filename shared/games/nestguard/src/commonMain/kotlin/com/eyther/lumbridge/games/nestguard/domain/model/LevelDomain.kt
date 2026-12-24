package com.eyther.lumbridge.games.nestguard.domain.model

/**
 * The story in order, four to a room, the fourth with its boss.
 *
 * @param helpers join in here, as does [power].
 * @param before told on the way in, and [after] once it is won.
 */
enum class LevelDomain(
    val room: RoomDomain,
    val helpers: List<HelperDomain> = emptyList(),
    val power: PowerDomain? = null,
    val before: StorySceneDomain? = null,
    val after: StorySceneDomain? = null,
) {
    UNDER_THE_TABLE(
        room = RoomDomain.KITCHEN,
        helpers = listOf(HelperDomain.MOSS, HelperDomain.PIP),
        before = StorySceneDomain.OPENING,
    ),
    BEHIND_THE_FRIDGE(room = RoomDomain.KITCHEN, power = PowerDomain.STEAM),
    ROUND_THE_DRAIN(room = RoomDomain.KITCHEN, helpers = listOf(HelperDomain.BRAM)),
    THE_PILLOW(
        room = RoomDomain.KITCHEN,
        power = PowerDomain.HONEY,
        before = StorySceneDomain.KITCHEN_BOSS,
        after = StorySceneDomain.KITCHEN_CLEAN,
    ),
    UNDER_THE_SOFA(
        room = RoomDomain.LIVING_ROOM,
        helpers = listOf(HelperDomain.WICK),
        before = StorySceneDomain.LIVING_ROOM_START,
    ),
    BOTH_ENDS_OF_THE_RUG(room = RoomDomain.LIVING_ROOM, power = PowerDomain.SCARE),
    ROUND_THE_LAMP(room = RoomDomain.LIVING_ROOM),
    THE_RADIATOR(
        room = RoomDomain.LIVING_ROOM,
        before = StorySceneDomain.LIVING_ROOM_BOSS,
        after = StorySceneDomain.LIVING_ROOM_CLEAN,
    ),
    NO_BULB(room = RoomDomain.ATTIC, before = StorySceneDomain.ATTIC_START),
    TWO_WAYS_UP(room = RoomDomain.ATTIC),
    ROUND_THE_TRUNK(room = RoomDomain.ATTIC),
    THE_PHOTO_BOX(
        room = RoomDomain.ATTIC,
        before = StorySceneDomain.ATTIC_BOSS,
        after = StorySceneDomain.ATTIC_CLEAN,
    ),
    ;

    val next: LevelDomain? get() = entries.getOrNull(ordinal + 1)

    companion object {
        fun inRoom(room: RoomDomain): List<LevelDomain> = entries.filter { it.room == room }
    }
}
