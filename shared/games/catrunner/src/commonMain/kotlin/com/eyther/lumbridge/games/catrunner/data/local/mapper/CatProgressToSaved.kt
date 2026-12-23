package com.eyther.lumbridge.games.catrunner.data.local.mapper

import com.eyther.lumbridge.games.catrunner.data.local.model.SavedCat
import com.eyther.lumbridge.games.catrunner.data.local.model.SavedMission
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain

internal fun CatProgressDomain.toSaved(): SavedCat = SavedCat(
    fish = fish,
    best = best,
    runs = runs,
    pigeons = pigeons,
    missions = missions.map { mission ->
        SavedMission(kind = mission.kind.name, level = mission.level)
    },
    nextMission = nextMission.name,
    missionsDone = missionsDone,
    disguises = disguises.map { it.name },
    worn = worn?.name,
    loot = loot.mapKeys { (loot, _) -> loot.name },
)
