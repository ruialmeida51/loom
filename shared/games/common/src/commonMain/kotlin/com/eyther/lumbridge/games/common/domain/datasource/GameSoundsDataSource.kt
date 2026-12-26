package com.eyther.lumbridge.games.common.domain.datasource

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import kotlinx.coroutines.flow.StateFlow

/** The loudspeaker, and whether it may be used. */
interface GameSoundsDataSource {
    val on: StateFlow<Boolean>

    /** Gets everything ready, and gives it all back when it is cancelled. */
    suspend fun run()

    suspend fun turn(on: Boolean)

    /** Off until [unmute], unless it was off already. */
    suspend fun mute()

    /** @return whether it was [mute] that had turned it off, and it is on again. */
    suspend fun unmute(): Boolean

    /** @param step how far up the scale, from 0. Something that keeps going climbs. */
    fun play(sound: GameSoundDomain, step: Int, volume: Float)
}
