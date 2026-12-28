package com.eyther.lumbridge.games.catrunner.domain.model

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeGear
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.map

private const val HUNDRED = 100

/**
 * One person's cat.
 *
 * @param open how many levels can be played, and [level] is the one that is next.
 * @param bests what was brought home from each finished level.
 * @param upgrades how many levels of each were bought.
 * @param runners the cats that are yours, and [runner] is the one that runs.
 */
data class CatProgressDomain(
    val fish: Int = 0,
    val open: Int = 1,
    val level: Int = 1,
    val bests: Map<Int, LevelBestDomain> = emptyMap(),
    val disguises: Set<DisguiseDomain> = emptySet(),
    val worn: DisguiseDomain? = null,
    val upgrades: Map<UpgradeDomain, Int> = emptyMap(),
    val runners: Set<RunnerDomain> = setOf(RunnerDomain.BLACK_CAT),
    val runner: RunnerDomain = RunnerDomain.BLACK_CAT,
) {
    val finished: Int get() = open - 1

    // What the next level is set off with.
    val gear: EscapeGear
        get() = EscapeGear(
            magnetSeconds = now(UpgradeDomain.MAGNET),
            springSeconds = now(UpgradeDomain.SPRINGS),
            closeSeconds = now(UpgradeDomain.HEAD_START),
            bubble = now(UpgradeDomain.BUBBLE) > 0,
        )

    // Whether it could pay for something in the shop that it does not have yet.
    val canBuy: Boolean
        get() {
            val prices = UpgradeDomain.entries.mapNotNull(::priceOf) +
                (RunnerDomain.entries - runners).map(RunnerDomain::price) +
                (DisguiseDomain.entries - disguises).map(DisguiseDomain::price)
            return prices.any { it <= fish }
        }

    /** What the next level of [upgrade] costs. Null when there is none. */
    fun priceOf(upgrade: UpgradeDomain): Int? = upgrade.prices.getOrNull(upgrades[upgrade] ?: 0)

    /** What [caught] fish are worth, with what fits into the pockets on top. */
    fun paidFor(caught: Int): Int =
        caught + (caught * now(UpgradeDomain.POCKETS) / HUNDRED).roundToInt()

    private fun now(upgrade: UpgradeDomain): Float = upgrade.at(upgrades[upgrade] ?: 0)
}
