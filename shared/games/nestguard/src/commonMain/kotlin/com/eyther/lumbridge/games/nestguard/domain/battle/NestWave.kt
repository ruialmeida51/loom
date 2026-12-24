package com.eyther.lumbridge.games.nestguard.domain.battle

/**
 * What comes in together.
 *
 * @param toughness how many times the usual health everything has.
 */
data class NestWave(val groups: List<WaveGroup>, val toughness: Float)
