package com.eyther.lumbridge.games.nestguard.presentation.mapper

import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.WaveGroup
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGlance
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotGlance

internal fun NestBattle.toGlance(): NestGlance = NestGlance(
    place = place,
    buttons = buttons,
    lives = lives,
    wavesCome = wavesCome,
    waves = waves,
    next = nextWave?.groups.orEmpty().together(),
    early = earlyButtons,
    charges = PowerDomain.entries
        .filter { it in allowedPowers }
        .associateWith { power -> charged(power) },
    spots = map.spots.mapIndexed { index, at ->
        val helper = helperOn(index)
        SpotGlance(at = at, built = helper?.built, asleep = helper?.asleep == true)
    },
)

private fun List<WaveGroup>.together(): List<WaveGroup> = groupBy { it.dust }
    .map { (dust, groups) -> WaveGroup(dust = dust, count = groups.sumOf { it.count }) }
