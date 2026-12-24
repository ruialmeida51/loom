package com.eyther.lumbridge.games.nestguard.domain.battle

/**
 * How a round went.
 *
 * @param stars 0 when it was lost.
 */
data class NestResult(
    val won: Boolean,
    val stars: Int,
    val wavesHeld: Int,
    val seconds: Float,
)
