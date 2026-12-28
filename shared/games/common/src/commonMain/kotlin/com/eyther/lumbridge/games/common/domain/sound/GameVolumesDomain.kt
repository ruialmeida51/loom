package com.eyther.lumbridge.games.common.domain.sound

private const val USUAL = 0.7f

/**
 * How loud the games are, from 0 to 1 each.
 *
 * @param on turns everything off at once, and what was set comes back with it.
 */
data class GameVolumesDomain(
    val on: Boolean = true,
    val music: Float = USUAL,
    val effects: Float = USUAL,
) {
    val musicHeard: Float get() = if (on) music else 0f
    val effectsHeard: Float get() = if (on) effects else 0f
    val anythingHeard: Boolean get() = musicHeard > 0 || effectsHeard > 0
}
