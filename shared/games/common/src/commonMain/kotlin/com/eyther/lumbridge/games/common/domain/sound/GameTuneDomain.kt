package com.eyther.lumbridge.games.common.domain.sound

// How intense music is where nothing is going on: menus, shops and galleries.
const val EASY_INTENSITY = 0.6f

/**
 * A tune the way one place of a game plays it.
 *
 * @param pace how fast. Slower is lower too, which is enough to tell two places apart.
 */
data class GameTuneDomain(val music: GameMusicDomain, val pace: Float = 1f)
