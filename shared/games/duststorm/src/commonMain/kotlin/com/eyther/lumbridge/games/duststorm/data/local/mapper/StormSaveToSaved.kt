package com.eyther.lumbridge.games.duststorm.data.local.mapper

import androidx.compose.foundation.lazy.grid.items
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedArm
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedNight
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedStorm
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import kotlinx.coroutines.flow.map

internal fun StormSaveDomain.toSaved(): SavedStorm = SavedStorm(
    buttons = buttons,
    upgrades = upgrades.mapKeys { (upgrade) -> upgrade.name },
    longest = longest,
    cleared = cleared,
    chests = chests,
    beaten = beaten.map { it.name },
    evolved = evolved.map { it.name },
    hero = hero.name,
    bright = bright,
    walksAlone = walksAlone,
    night = night?.toSaved(),
)

private fun StormNightDomain.toSaved(): SavedNight = SavedNight(
    hero = hero.name,
    life = life,
    seconds = seconds,
    level = level,
    crumbs = crumbs,
    weapons = weapons.map { (weapon, arm) ->
        SavedArm(weapon = weapon.name, level = arm.level, evolved = arm.evolved)
    },
    items = items.mapKeys { (item) -> item.name },
    cleared = cleared,
    buttons = buttons,
    swaps = swaps,
    again = again,
    polish = polish,
    owed = owed,
    chests = chests,
    bosses = bosses,
    beaten = beaten.map { it.name },
    evolved = evolved.map { it.name },
    endless = endless,
)
