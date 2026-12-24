package com.eyther.lumbridge.games.nestguard.domain.battle

/**
 * What a round has in store.
 *
 * @param waves how many there are, or null when they never stop.
 * @param wave counts from 0.
 */
class NestPlan(
    val buttons: Int,
    val waves: Int?,
    val wave: (index: Int) -> NestWave,
)
