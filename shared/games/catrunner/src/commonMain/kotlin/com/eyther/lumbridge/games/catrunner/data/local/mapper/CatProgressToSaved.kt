package com.eyther.lumbridge.games.catrunner.data.local.mapper

import com.eyther.lumbridge.games.catrunner.data.local.model.SavedCat
import com.eyther.lumbridge.games.catrunner.data.local.model.SavedLevelBest
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import kotlinx.coroutines.flow.map

internal fun CatProgressDomain.toSaved(): SavedCat = SavedCat(
    fish = fish,
    open = open,
    level = level,
    bests = bests.mapValues { (_, best) ->
        SavedLevelBest(fish = best.fish, secrets = best.secrets)
    },
    disguises = disguises.map { it.name },
    worn = worn?.name,
    upgrades = upgrades.mapKeys { (upgrade, _) -> upgrade.name },
    runners = runners.map { it.name },
    runner = runner.name,
)
