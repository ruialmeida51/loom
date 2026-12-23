package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val KNOWN_WEAPON = 3f
private const val NEW_WEAPON = 2f
private const val KNOWN_ITEM = 2f
private const val WANTED_ITEM = 3f
private const val NEW_ITEM = 1.4f

/**
 * Decides what is offered.
 *
 * @param weapons those this person has found so far.
 */
internal class StormBag(private val weapons: List<StormWeaponDomain>, private val dice: Dice) {

    /** Never the same thing twice, and always enough to choose from. */
    fun deal(night: StormNightDomain, count: Int = StormTuning.PICKS): List<StormPickDomain> {
        val pool = pool(night).toMutableList()
        val picks = buildList {
            while (size < count && pool.isNotEmpty()) {
                var roll = dice.roll() * pool.sumOf { it.second.toDouble() }.toFloat()
                val chosen = pool.firstOrNull { (_, weight) ->
                    roll -= weight
                    roll <= 0
                } ?: pool.last()
                pool -= chosen
                add(chosen.first)
            }
        }
        return (picks + StormPickDomain.Polish + StormPickDomain.Biscuit)
            .take(maxOf(count, picks.size))
    }

    /** A chest is the only place where something can evolve. */
    fun fromChest(night: StormNightDomain): StormPickDomain {
        val ripe = night.weapons.entries.firstOrNull { (weapon, arm) ->
            arm.level >= StormTuning.LAST_LEVEL && !arm.evolved && night.item(weapon.mate) > 0
        }
        return if (ripe == null) {
            deal(night = night, count = 1).first()
        } else {
            StormPickDomain.Evolve(ripe.key)
        }
    }

    private fun pool(night: StormNightDomain): List<Pair<StormPickDomain, Float>> {
        val offeredWeapons = weapons.filter { weapon ->
            val arm = night.weapons[weapon]
            if (arm == null) {
                night.weapons.size < StormTuning.MOST_WEAPONS
            } else {
                arm.level < StormTuning.LAST_LEVEL
            }
        }
        val offeredItems = StormItemDomain.entries.filter { item ->
            val count = night.item(item)
            if (count == 0) night.items.size < StormTuning.MOST_ITEMS else count < item.most
        }
        return offeredWeapons.map { weapon ->
            val weight = if (weapon in night.weapons) KNOWN_WEAPON else NEW_WEAPON
            StormPickDomain.Weapon(weapon) to weight
        } + offeredItems.map { item ->
            val weight = when {
                item in night.items -> KNOWN_ITEM
                night.weapons.keys.any { it.mate == item } -> WANTED_ITEM
                else -> NEW_ITEM
            }
            StormPickDomain.Item(item) to weight
        }
    }
}
