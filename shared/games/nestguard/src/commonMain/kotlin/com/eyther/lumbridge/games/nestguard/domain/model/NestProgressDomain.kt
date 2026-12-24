package com.eyther.lumbridge.games.nestguard.domain.model

import com.eyther.lumbridge.games.nestguard.domain.NestTuning

/**
 * Everything one person has done in the house so far.
 *
 * @param stars the best of each level that was won, from 1 to 3.
 * @param told scenes of the story are not told twice on their own.
 * @param met what each kind of dust does is said the first time only.
 * @param bestWaves held in one go on the stairs.
 * @param run null when nothing was left halfway.
 */
data class NestProgressDomain(
    val stars: Map<LevelDomain, Int> = emptyMap(),
    val upgrades: Map<UpgradeDomain, Int> = emptyMap(),
    val told: Set<StorySceneDomain> = emptySet(),
    val met: Set<DustDomain> = emptySet(),
    val bestWaves: Int = 0,
    val run: NestRunDomain? = null,
) {
    val furthest: LevelDomain
        get() = LevelDomain.entries.firstOrNull { it !in stars } ?: LevelDomain.entries.last()

    val stairsOpen: Boolean get() = LevelDomain.entries.last() in stars

    val starsWon: Int get() = stars.values.sum()

    val starsLeft: Int
        get() = starsWon - upgrades.values.sumOf { rank -> NestTuning.starsFor(rank) }

    // Whoever joined stays, also in the levels before.
    val helpers: Set<HelperDomain>
        get() = LevelDomain.entries.take(furthest.ordinal + 1).flatMap { it.helpers }.toSet()

    val powers: Set<PowerDomain>
        get() = LevelDomain.entries.take(furthest.ordinal + 1).mapNotNull { it.power }.toSet()

    fun isOpen(level: LevelDomain): Boolean = level <= furthest

    fun rank(upgrade: UpgradeDomain): Int = upgrades[upgrade] ?: 0

    /** Null when it cannot get any better. */
    fun price(upgrade: UpgradeDomain): Int? {
        val rank = rank(upgrade)
        return if (rank == NestTuning.HIGHEST_RANK) null else rank + 1
    }

    fun withUpgrade(upgrade: UpgradeDomain): NestProgressDomain {
        val price = price(upgrade)
        if (price == null || price > starsLeft) return this
        return copy(upgrades = upgrades + (upgrade to rank(upgrade) + 1))
    }

    fun withWon(level: LevelDomain, stars: Int): NestProgressDomain =
        copy(stars = this.stars + (level to maxOf(stars, this.stars[level] ?: 0)))
}
