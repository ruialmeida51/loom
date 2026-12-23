package com.eyther.lumbridge.games.shedwar.data.local.mapper

import com.eyther.lumbridge.games.shedwar.data.local.model.SavedSheds
import com.eyther.lumbridge.games.shedwar.data.local.model.SavedStreet
import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain

internal fun SavedSheds.toDomain(): ShedRecordDomain = ShedRecordDomain(
    wins = wins.byFeud(),
    quickest = quickest.byFeud(),
    bestStreet = bestStreet,
    street = street?.toDomain(),
)

// A street this version does not know starts again. The best one is kept.
private fun SavedStreet.toDomain(): StreetDomain? {
    val age = named<AgeDomain>(age) ?: return null
    if (number < 1 || places !in 1..ShedTuning.PLACES) return null
    return StreetDomain(
        number = number,
        age = age,
        coins = coins,
        experience = experience,
        turrets = turrets.mapNotNull { named<AgeDomain>(it) }.take(places),
        places = places,
        lifePart = lifePart.coerceIn(ShedTuning.STREET_MENDS, 1f),
    )
}

private fun Map<String, Int>.byFeud(): Map<FeudDomain, Int> =
    FeudDomain.entries.mapNotNull { feud -> this[feud.name]?.let { feud to it } }.toMap()

private inline fun <reified T : Enum<T>> named(name: String?): T? =
    enumValues<T>().firstOrNull { it.name == name }
