package com.eyther.lumbridge.games.duststorm.domain.model

import com.eyther.lumbridge.games.duststorm.domain.StormTuning

/**
 * One person's nights.
 *
 * @param longest in seconds.
 * @param lasted the longest night in each room.
 * @param dawned where somebody saw the sun come up.
 * @param level the highest anybody got to in one night.
 * @param wild everybody is quicker, in a room that has seen the dawn.
 * @param bright a sunny room and friendly dust, for smaller players.
 * @param walksAlone the hero finds their own way, until a finger takes over.
 * @param night the one that was left, to carry on with.
 */
data class StormSaveDomain(
    val buttons: Int = 60,
    val upgrades: Map<StormUpgradeDomain, Int> = emptyMap(),
    val longest: Float = 0f,
    val lasted: Map<StormRoomDomain, Float> = emptyMap(),
    val level: Int = 1,
    val cleared: Int = 0,
    val boxes: Int = 0,
    val chests: Int = 0,
    val beaten: Set<StormBossDomain> = emptySet(),
    val dawned: Set<StormRoomDomain> = emptySet(),
    val evolved: Set<StormWeaponDomain> = emptySet(),
    val hero: StormHeroDomain = StormHeroDomain.MOSS,
    val room: StormRoomDomain = StormRoomDomain.LIVING_ROOM,
    val wild: Boolean = false,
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
        lasted = lasted + (ended.room to maxOf(lastedIn(ended.room), ended.seconds)),
        level = maxOf(level, ended.level),
        cleared = cleared + ended.cleared,
        boxes = boxes + ended.boxes,
        chests = chests + ended.chests,
        beaten = beaten + ended.beaten,
        dawned = if (ended.won) dawned + ended.room else dawned,
        evolved = evolved + ended.evolved,
        night = null,
    )

    fun lastedIn(room: StormRoomDomain): Float = lasted[room] ?: 0f

    /** Somebody saw the sun come up in [room]. From then on it can be wild. */
    fun hasDawned(room: StormRoomDomain): Boolean = room in dawned

    /** From 0 to 1. */
    fun part(find: StormFindDomain): Float = when (find) {
        StormFindDomain.PIP -> longest / StormTuning.PIP_SECONDS
        StormFindDomain.DUCKS -> cleared / StormTuning.DUCKS_CLEARED
        StormFindDomain.MARBLES -> chests / StormTuning.MARBLES_CHESTS
        StormFindDomain.KITCHEN -> longest / StormTuning.KITCHEN_SECONDS
        StormFindDomain.IDEAS -> level / StormTuning.IDEAS_LEVEL
        StormFindDomain.WICK -> evolved.size.toFloat()
        StormFindDomain.HANGER -> boxes / StormTuning.HANGER_BOXES
        StormFindDomain.TOAST -> beaten(StormBossDomain.LEFT_SOCK)
        StormFindDomain.BRAM, StormFindDomain.ATTIC ->
            if (hasDawned(StormRoomDomain.LIVING_ROOM)) 1f else 0f
        StormFindDomain.ROBOT -> lastedIn(StormRoomDomain.KITCHEN) / StormTuning.ROOM_SECONDS
        StormFindDomain.ALARM -> level / StormTuning.ALARM_LEVEL
        StormFindDomain.FATIMA -> cleared / StormTuning.FATIMA_CLEARED
        StormFindDomain.CUSHION -> lastedIn(StormRoomDomain.ATTIC) / StormTuning.ROOM_SECONDS
        StormFindDomain.NUMBER_SIX -> evolved.size / StormTuning.NUMBER_SIX_EVOLVED
        StormFindDomain.GARDEN -> beaten(StormBossDomain.FRIDGE)
        StormFindDomain.DUKE -> beaten(StormBossDomain.WARDROBE)
        StormFindDomain.LANDLORD -> beaten(StormBossDomain.GNOME)
    }.coerceAtMost(1f)

    // Of everything there is to find, the evolved weapons included.
    val found: Int get() = StormFindDomain.entries.count(::has) + evolved.size

    fun has(find: StormFindDomain): Boolean = part(find) >= 1

    fun has(hero: StormHeroDomain): Boolean = hero.find?.let(::has) ?: true

    fun has(weapon: StormWeaponDomain): Boolean = weapon.find?.let(::has) ?: true

    fun has(room: StormRoomDomain): Boolean = room.find?.let(::has) ?: true

    private fun beaten(boss: StormBossDomain): Float = if (boss in beaten) 1f else 0f
}
