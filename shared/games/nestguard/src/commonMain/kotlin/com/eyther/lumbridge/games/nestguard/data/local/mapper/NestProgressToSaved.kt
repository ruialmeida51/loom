package com.eyther.lumbridge.games.nestguard.data.local.mapper

import com.eyther.lumbridge.games.nestguard.data.local.model.SavedHelper
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedNest
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedRun
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestRunDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain

internal fun NestProgressDomain.toSaved(): SavedNest = SavedNest(
    levelStars = stars.mapKeys { (level, _) -> level.name },
    upgrades = upgrades.mapKeys { (upgrade, _) -> upgrade.name },
    told = told.map { it.name },
    met = met.map { it.name },
    bestWaves = bestWaves,
    run = run?.toSaved(),
)

private fun NestRunDomain.toSaved() = SavedRun(
    level = when (val where = place) {
        is PlaceDomain.Level -> where.level.name
        is PlaceDomain.Stairs -> null
    },
    wavesCome = wavesCome,
    lives = lives,
    buttons = buttons,
    built = built.map { helper ->
        SavedHelper(
            spot = helper.spot,
            helper = helper.helper.name,
            level = helper.level,
            way = helper.way?.name,
            paid = helper.paid,
        )
    },
)
