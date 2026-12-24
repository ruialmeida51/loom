package com.eyther.lumbridge.games.common.domain.datasource

import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import kotlinx.coroutines.flow.StateFlow

/** The tune behind a game, and whether it may be heard. */
interface GameMusicDataSource {
    val on: StateFlow<Boolean>

    /** Plays what is asked for, until it is cancelled. */
    suspend fun run()

    suspend fun turn(on: Boolean)

    /** @param music nothing stops the tune. */
    fun play(music: GameMusicDomain?)

    /** Quiet for a moment, because something else has a tune of its own. */
    fun hush()
}
