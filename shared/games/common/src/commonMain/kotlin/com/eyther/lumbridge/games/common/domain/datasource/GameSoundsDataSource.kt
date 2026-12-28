package com.eyther.lumbridge.games.common.domain.datasource

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain

/** The loudspeaker. */
interface GameSoundsDataSource {
    /** Gets everything ready, and gives it all back when it is cancelled. */
    suspend fun run()

    /** @param step how far up the scale, from 0. Something that keeps going climbs. */
    fun play(sound: GameSoundDomain, step: Int, volume: Float)
}
