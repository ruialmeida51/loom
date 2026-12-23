package com.eyther.lumbridge.games.shedwar.data.local.mapper

import com.eyther.lumbridge.games.shedwar.data.local.model.SavedSheds
import com.eyther.lumbridge.games.shedwar.data.local.model.SavedStreet
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain

internal fun ShedRecordDomain.toSaved(): SavedSheds = SavedSheds(
    wins = wins.mapKeys { (feud, _) -> feud.name },
    quickest = quickest.mapKeys { (feud, _) -> feud.name },
    bestStreet = bestStreet,
    street = street?.toSaved(),
)

private fun StreetDomain.toSaved() = SavedStreet(
    number = number,
    age = age.name,
    coins = coins,
    experience = experience,
    turrets = turrets.map { it.name },
    places = places,
    lifePart = lifePart,
)
