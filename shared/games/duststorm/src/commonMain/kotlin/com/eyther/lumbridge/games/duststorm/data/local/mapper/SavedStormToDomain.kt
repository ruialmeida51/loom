package com.eyther.lumbridge.games.duststorm.data.local.mapper

import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedNight
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedStorm
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

// A name this version does not know is left out, so a save from a newer one still opens.
internal fun SavedStorm.toDomain(): StormSaveDomain = StormSaveDomain(
    buttons = buttons,
    upgrades = upgrades.known(StormUpgradeDomain.entries),
    longest = longest,
    cleared = cleared,
    chests = chests,
    beaten = beaten.known(StormBossDomain.entries),
    evolved = evolved.known(StormWeaponDomain.entries),
    hero = StormHeroDomain.entries.firstOrNull { it.name == hero } ?: StormHeroDomain.MOSS,
    bright = bright,
    walksAlone = walksAlone,
    night = night?.toDomain(),
)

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
        seconds = seconds,
        level = level,
        crumbs = crumbs,
        weapons = arms.toMap(),
        items = items.known(StormItemDomain.entries),
        cleared = cleared,
        buttons = buttons,
        swaps = swaps,
        again = again,
        polish = polish,
        owed = owed,
        chests = chests,
        bosses = bosses,
        beaten = beaten.known(StormBossDomain.entries),
        evolved = evolved.known(StormWeaponDomain.entries),
        endless = endless,
    )
}

private fun <T : Enum<T>> List<String>.known(entries: List<T>): Set<T> =
    entries.filter { it.name in this }.toSet()

private fun <T : Enum<T>> Map<String, Int>.known(entries: List<T>): Map<T, Int> =
    entries.filter { it.name in this }.associateWith { getValue(it.name) }
