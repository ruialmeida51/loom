package com.eyther.lumbridge.games.common.domain.datasource

import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import kotlinx.coroutines.flow.StateFlow

/** The tune behind a game, and whether it may be heard. */
interface GameMusicDataSource {
    val on: StateFlow<Boolean>

    /** Plays what is asked for, until it is cancelled. */
    suspend fun run()

    suspend fun turn(on: Boolean)

    /** Off until [unmute], unless it was off already. */
    suspend fun mute()

    /** @return whether it was [mute] that had turned it off, and it is on again. */
    suspend fun unmute(): Boolean

    /** @param music nothing stops the tune. */
    fun play(music: GameMusicDomain?)

    /** Quiet for a moment, because something else has a tune of its own. */
    fun hush()
}
