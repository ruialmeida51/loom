package com.eyther.lumbridge.games.common.domain.datasource

import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain

/** The tune behind a game. */
interface GameMusicDataSource {
    /** Plays what is asked for, until it is cancelled. */
    suspend fun run()

    /** @param tune nothing stops the music. */
    fun play(tune: GameTuneDomain?)

    /** @param intensity from 0, calm and muffled, to 1, everything open. */
    fun feel(intensity: Float)

    /** Quiet for a moment, because something else has a tune of its own. */
    fun hush()
}
