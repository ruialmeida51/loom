package com.eyther.lumbridge.games.nestguard.domain.battle

/**
 * What a helper can do from where it stands.
 *
 * @param every how many seconds between two goes. 0 never stops.
 * @param damage of one go, or of a second when it never stops.
 * @param targets how many it reaches in one go.
 * @param splash everything this close to the target is hit as well.
 * @param slow what is left of the speed of whatever it hit. 1 does nothing.
 * @param push how far back dust is swept.
 * @param stun how many seconds dust stands still.
 */
data class HelperStats(
    val reach: Float,
    val every: Float,
    val damage: Float,
    val targets: Int = 1,
    val splash: Float = 0f,
    val slow: Float = 1f,
    val push: Float = 0f,
    val stun: Float = 0f,
)
