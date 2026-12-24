package com.eyther.lumbridge.games.nestguard.domain.battle

/**
 * What a kind of dust is made of.
 *
 * @param speed in board units a second.
 * @param reward in buttons.
 * @param size from its middle to its edge.
 * @param lives it takes when it gets to the end.
 * @param bite how much of a doorstop it wears down in a second.
 */
data class DustStats(
    val health: Float,
    val speed: Float,
    val reward: Int,
    val size: Float = 12f,
    val lives: Int = 1,
    val bite: Float = 9f,
)
