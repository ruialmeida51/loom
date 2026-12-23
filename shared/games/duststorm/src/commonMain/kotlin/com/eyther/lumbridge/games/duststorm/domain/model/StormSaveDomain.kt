package com.eyther.lumbridge.games.duststorm.domain.model

import com.eyther.lumbridge.games.duststorm.domain.StormTuning

/**
 * One person's nights.
 *
 * @param longest in seconds.
 * @param bright a sunny room and friendly dust, for smaller players.
 * @param walksAlone the hero finds their own way, until a finger takes over.
 * @param night the one that was left, to carry on with.
 */
data class StormSaveDomain(
    val buttons: Int = 60,
    val upgrades: Map<StormUpgradeDomain, Int> = emptyMap(),
    val longest: Float = 0f,
    val cleared: Int = 0,
    val chests: Int = 0,
    val beaten: Set<StormBossDomain> = emptySet(),
    val evolved: Set<StormWeaponDomain> = emptySet(),
    val hero: StormHeroDomain = StormHeroDomain.MOSS,
    val bright: Boolean = false,
    val walksAlone: Boolean = false,
    val night: StormNightDomain? = null,
) {
    fun upgrade(upgrade: StormUpgradeDomain): Int = upgrades[upgrade] ?: 0

    /** Null when there is nothing left to buy of it. */
    fun cost(upgrade: StormUpgradeDomain): Int? {
        val next = upgrade(upgrade) + 1
        return if (next > upgrade.most) null else upgrade.cost * next
    }

    fun bought(upgrade: StormUpgradeDomain): StormSaveDomain {
        val cost = cost(upgrade)
        if (cost == null || cost > buttons) return this
        return copy(
            buttons = buttons - cost,
            upgrades = upgrades + (upgrade to upgrade(upgrade) + 1),
        )
    }

    /** Every button that went into upgrades comes back. */
    fun takenBack(): StormSaveDomain = copy(
        buttons = buttons + upgrades.entries.sumOf { (upgrade, level) ->
            upgrade.cost * (1..level).sum()
        },
        upgrades = emptyMap(),
    )

    /** With what [ended] brought in. It counts even when it was a bad night. */
    fun after(ended: StormNightDomain): StormSaveDomain = copy(
        buttons = buttons + StormTuning.pay(ended),
        longest = maxOf(longest, ended.seconds),
        cleared = cleared + ended.cleared,
        chests = chests + ended.chests,
        beaten = beaten + ended.beaten,
        evolved = evolved + ended.evolved,
        night = null,
    )

    /** From 0 to 1. */
    fun part(find: StormFindDomain): Float = when (find) {
        StormFindDomain.PIP -> longest / StormTuning.PIP_SECONDS
        StormFindDomain.DUCKS -> cleared / StormTuning.DUCKS_CLEARED
        StormFindDomain.MARBLES -> chests / StormTuning.MARBLES_CHESTS
        StormFindDomain.WICK -> evolved.size.toFloat()
        StormFindDomain.TOAST -> if (StormBossDomain.LEFT_SOCK in beaten) 1f else 0f
        StormFindDomain.BRAM -> if (StormBossDomain.DUKE in beaten) 1f else 0f
    }.coerceAtMost(1f)

    // Of everything there is to find, the evolved weapons included.
    val found: Int get() = StormFindDomain.entries.count(::has) + evolved.size

    fun has(find: StormFindDomain): Boolean = part(find) >= 1

    fun has(hero: StormHeroDomain): Boolean = when (hero) {
        StormHeroDomain.MOSS -> true
        StormHeroDomain.PIP -> has(StormFindDomain.PIP)
        StormHeroDomain.WICK -> has(StormFindDomain.WICK)
        StormHeroDomain.BRAM -> has(StormFindDomain.BRAM)
    }

    fun has(weapon: StormWeaponDomain): Boolean = when (weapon) {
        StormWeaponDomain.DUCKS -> has(StormFindDomain.DUCKS)
        StormWeaponDomain.MARBLES -> has(StormFindDomain.MARBLES)
        StormWeaponDomain.TOAST -> has(StormFindDomain.TOAST)
        StormWeaponDomain.SPINES,
        StormWeaponDomain.STEAM,
        StormWeaponDomain.LIGHT,
        StormWeaponDomain.BROOM -> true
    }
}
