package com.eyther.lumbridge.games.duststorm.data.local.mapper

import com.eyther.lumbridge.games.duststorm.data.local.model.SavedNight
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedStorm
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

// A name this version does not know is left out, so a save from a newer one still opens.
internal fun SavedStorm.toDomain(): StormSaveDomain = StormSaveDomain(
    buttons = buttons,
    upgrades = upgrades.known(StormUpgradeDomain.entries),
    longest = longest,
    lasted = lasted.known(StormRoomDomain.entries),
    level = level,
    cleared = cleared,
    boxes = boxes,
    chests = chests,
    beaten = beaten.known(StormBossDomain.entries),
    dawned = dawns(),
    evolved = evolved.known(StormWeaponDomain.entries),
    hero = StormHeroDomain.entries.firstOrNull { it.name == hero } ?: StormHeroDomain.MOSS,
    room = room.toRoom(),
    wild = wild,
    bright = bright,
    walksAlone = walksAlone,
    night = night?.toDomain(),
)

// Before the dawns were kept, whoever ends the night had to do as proof.
private fun SavedStorm.dawns(): Set<StormRoomDomain> =
    dawned?.known(StormRoomDomain.entries)
        ?: StormRoomDomain.entries.filter { it.dawnBoss.name in beaten }.toSet()

private fun SavedNight.toDomain(): StormNightDomain? {
    val hero = StormHeroDomain.entries.firstOrNull { it.name == hero } ?: return null
    val arms = weapons.mapNotNull { saved ->
        StormWeaponDomain.entries.firstOrNull { it.name == saved.weapon }?.let { weapon ->
            weapon to StormArmDomain(level = saved.level, evolved = saved.evolved)
        }
    }
    return StormNightDomain(
        hero = hero,
        life = life,
        room = room.toRoom(),
        wild = wild,
        seconds = seconds,
        level = level,
        crumbs = crumbs,
        weapons = arms.toMap(),
        items = items.known(StormItemDomain.entries),
        ideas = ideas.known(StormIdeaDomain.entries),
        cleared = cleared,
        boxes = boxes,
        buttons = buttons,
        swaps = swaps,
        refusals = refusals,
        refused = refusedWeapons.known(StormWeaponDomain.entries)
            .map(StormPickDomain::Weapon)
            .toSet<StormPickDomain>() +
            refusedItems.known(StormItemDomain.entries).map(StormPickDomain::Item),
        again = again,
        polish = polish,
        owed = owed,
        thought = thought,
        chests = chests,
        bosses = bosses,
        taken = taken.known(StormItemDomain.entries),
        beaten = beaten.known(StormBossDomain.entries),
        evolved = evolved.known(StormWeaponDomain.entries),
        endless = endless,
    )
}

private fun String?.toRoom(): StormRoomDomain =
    StormRoomDomain.entries.firstOrNull { it.name == this } ?: StormRoomDomain.LIVING_ROOM

private fun <T : Enum<T>> List<String>.known(entries: List<T>): Set<T> =
    entries.filter { it.name in this }.toSet()

private fun <T : Enum<T>, V : Any> Map<String, V>.known(entries: List<T>): Map<T, V> =
    entries.filter { it.name in this }.associateWith { getValue(it.name) }
