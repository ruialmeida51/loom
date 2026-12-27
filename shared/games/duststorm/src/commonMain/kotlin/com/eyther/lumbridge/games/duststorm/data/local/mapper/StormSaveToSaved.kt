package com.eyther.lumbridge.games.duststorm.data.local.mapper

import com.eyther.lumbridge.games.duststorm.data.local.model.SavedArm
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedNight
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedStorm
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain

internal fun StormSaveDomain.toSaved(): SavedStorm = SavedStorm(
    buttons = buttons,
    upgrades = upgrades.mapKeys { (upgrade) -> upgrade.name },
    longest = longest,
    lasted = lasted.mapKeys { (room) -> room.name },
    level = level,
    cleared = cleared,
    boxes = boxes,
    chests = chests,
    beaten = beaten.map { it.name },
    dawned = dawned.map { it.name },
    evolved = evolved.map { it.name },
    hero = hero.name,
    room = room.name,
    wild = wild,
    bright = bright,
    walksAlone = walksAlone,
    night = night?.toSaved(),
)

private fun StormNightDomain.toSaved(): SavedNight = SavedNight(
    hero = hero.name,
    life = life,
    room = room.name,
    wild = wild,
    seconds = seconds,
    level = level,
    crumbs = crumbs,
    weapons = weapons.map { (weapon, arm) ->
        SavedArm(weapon = weapon.name, level = arm.level, evolved = arm.evolved)
    },
    items = items.mapKeys { (item) -> item.name },
    ideas = ideas.map { it.name },
    cleared = cleared,
    boxes = boxes,
    buttons = buttons,
    swaps = swaps,
    refusals = refusals,
    refusedWeapons = refused.filterIsInstance<StormPickDomain.Weapon>().map { it.weapon.name },
    refusedItems = refused.filterIsInstance<StormPickDomain.Item>().map { it.item.name },
    again = again,
    polish = polish,
    owed = owed,
    thought = thought,
    chests = chests,
    bosses = bosses,
    taken = taken.map { it.name },
    beaten = beaten.map { it.name },
    evolved = evolved.map { it.name },
    endless = endless,
)
