package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain

/** The night with [pick] in the bag. */
internal fun StormNightDomain.taking(
    pick: StormPickDomain,
    upgrades: Map<StormUpgradeDomain, Int>,
): StormNightDomain = when (pick) {
    is StormPickDomain.Weapon -> {
        val arm = weapons[pick.weapon]
        val next = if (arm == null) StormArmDomain() else arm.copy(level = arm.level + 1)
        copy(weapons = weapons + (pick.weapon to next))
    }
    is StormPickDomain.Item -> {
        val before = StormRules(upgrades = upgrades, night = this).mostLife
        val taken = copy(items = items + (pick.item to item(pick.item) + 1))
        // More room for life comes with the life to fill it.
        val more = StormRules(upgrades = upgrades, night = taken).mostLife - before
        taken.copy(life = life + more)
    }
    is StormPickDomain.Evolve -> copy(
        weapons = weapons + (
            pick.weapon to StormArmDomain(level = StormTuning.LAST_LEVEL, evolved = true)
        ),
        evolved = evolved + pick.weapon,
    )
    is StormPickDomain.Polish -> copy(polish = polish + 1)
    is StormPickDomain.Biscuit -> copy(
        life = (life + StormTuning.BISCUIT_PICK)
            .coerceAtMost(StormRules(upgrades = upgrades, night = this).mostLife),
    )
    is StormPickDomain.Buttons -> copy(buttons = buttons + StormTuning.CHEST_BUTTONS)
}
