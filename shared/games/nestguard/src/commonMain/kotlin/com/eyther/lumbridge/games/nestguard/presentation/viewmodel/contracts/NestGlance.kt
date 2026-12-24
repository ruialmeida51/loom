package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.nestguard.domain.battle.WaveGroup
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain

/**
 * What the controls around the board show. The board itself reads the battle on every frame.
 *
 * @param waves null when they never stop.
 * @param next what comes in with the next wave, or empty after the last.
 * @param early what calling it now pays.
 * @param charges how ready each power is, from 0 to 1.
 */
data class NestGlance(
    val place: PlaceDomain,
    val buttons: Int,
    val lives: Int,
    val wavesCome: Int,
    val waves: Int?,
    val next: List<WaveGroup>,
    val early: Int,
    val charges: Map<PowerDomain, Float>,
    val spots: List<SpotGlance>,
)
