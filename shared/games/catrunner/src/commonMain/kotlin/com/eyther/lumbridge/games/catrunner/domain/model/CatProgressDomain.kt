package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * One person's cat.
 *
 * @param pigeons every one ever landed on.
 * @param nextMission the kind that comes after the three [missions] being worked on.
 * @param upgrades how many levels of each were bought.
 * @param runners the cats that are yours, and [runner] is the one that runs.
 * @param place where the next run takes place.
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
    val upgrades: Map<UpgradeDomain, Int> = emptyMap(),
    val runners: Set<RunnerDomain> = setOf(RunnerDomain.BLACK_CAT),
    val runner: RunnerDomain = RunnerDomain.BLACK_CAT,
    val place: PlaceDomain = PlaceDomain.ROOFTOPS,
    val loot: Map<LootDomain, Int> = emptyMap(),
) {
    // What the next run is set off with.
    val gear: RunGearDomain
        get() = RunGearDomain(
            levels = upgrades,
            perks = runner.perks + (worn?.perks ?: PerksDomain()),
        )

    // Whether it could pay for something in the shop that it does not have yet.
    val canBuy: Boolean
        get() {
            val prices = UpgradeDomain.entries.mapNotNull(::priceOf) +
                (RunnerDomain.entries - runners).map(RunnerDomain::price) +
                (DisguiseDomain.entries - disguises).map(DisguiseDomain::price)
            return prices.any { it <= fish }
        }

    fun isOpen(place: PlaceDomain): Boolean = best >= place.opensAt

    /** What the next level of [upgrade] costs. Null when there is none. */
    fun priceOf(upgrade: UpgradeDomain): Int? = upgrade.prices.getOrNull(upgrades[upgrade] ?: 0)
}
