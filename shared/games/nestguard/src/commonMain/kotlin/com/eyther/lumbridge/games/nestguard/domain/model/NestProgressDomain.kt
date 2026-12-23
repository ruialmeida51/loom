package com.eyther.lumbridge.games.nestguard.domain.model

import com.eyther.lumbridge.games.nestguard.domain.NestTuning

/**
 * Everything one person has done in the house so far.
 *
 * @param scene the part of the story being told, which holds everything else still.
 * @param offer the helpers to choose from, or empty.
 * @param choosingFix the room is clean and waits for one thing to be mended.
 * @param finished every room is clean. The stairs and the spring clean are what is left.
 * @param spots where heroes were put by hand, for each layout.
 */
data class NestProgressDomain(
    val buttons: Double = 0.0,
    val heroes: Map<HeroDomain, HeroProgressDomain> = HeroDomain.entries.associateWith {
        HeroProgressDomain()
    },
    val team: List<HeroDomain> = listOf(HeroDomain.PIP, HeroDomain.MOSS),
    val found: Set<GearDomain> = emptySet(),
    val room: RoomDomain = RoomDomain.KITCHEN,
    val wave: Int = 1,
    val helpers: List<HelperDomain> = emptyList(),
    val offer: List<HelperDomain> = emptyList(),
    val fixes: Set<HouseFixDomain> = emptySet(),
    val choosingFix: Boolean = false,
    val finished: Boolean = false,
    val springCleans: Int = 0,
    val twist: TwistDomain? = null,
    val scene: StorySceneDomain? = StorySceneDomain.OPENING,
    val spots: Map<String, Map<HeroDomain, SpotDomain>> = emptyMap(),
    val climb: ClimbDomain? = null,
) {
    val climbing: Boolean get() = climb?.climbing == true
    val stairsOpen: Boolean get() = finished || springCleans > 0 || climb != null

    // The story or a choice about the house waits for you. Nothing moves meanwhile.
    val held: Boolean get() = scene != null || choosingFix || finished && !climbing

    // Over every room, spring clean and stair, so that starting over adds to it.
    val wavesHeld: Int
        get() {
            val house = RoomDomain.entries.size * NestTuning.WAVES
            val now = if (finished) house else room.ordinal * NestTuning.WAVES + wave - 1
            return springCleans * house + now + (climb?.best ?: 0)
        }

    fun hero(hero: HeroDomain): HeroProgressDomain = heroes.getValue(hero)

    fun wearer(gear: GearDomain): HeroDomain? =
        HeroDomain.entries.firstOrNull { hero -> gear in hero(hero).gear.values }

    fun withHero(
        hero: HeroDomain,
        change: (progress: HeroProgressDomain) -> HeroProgressDomain,
    ): NestProgressDomain = copy(heroes = heroes + (hero to change(hero(hero))))
}
