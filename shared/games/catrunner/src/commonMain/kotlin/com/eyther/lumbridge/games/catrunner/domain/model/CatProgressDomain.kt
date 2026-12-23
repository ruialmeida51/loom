package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * One person's cat.
 *
 * @param pigeons every one ever landed on.
 * @param nextMission the kind that comes after the three [missions] being worked on.
 * @param loot everything ever knocked off.
 */
data class CatProgressDomain(
    val fish: Int = 0,
    val best: Int = 0,
    val runs: Int = 0,
    val pigeons: Int = 0,
    val missions: List<MissionDomain> = MissionKindDomain.entries.take(3).map(::MissionDomain),
    val nextMission: MissionKindDomain = MissionKindDomain.CLOSE,
    val missionsDone: Int = 0,
    val disguises: Set<DisguiseDomain> = emptySet(),
    val worn: DisguiseDomain? = null,
    val loot: Map<LootDomain, Int> = emptyMap(),
)
