package com.eyther.lumbridge.games.hub.data.fixtures

import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain

class SoundsFixture : GameSoundsDataSource {
    val volumes = mutableListOf<Float>()

    override suspend fun run() = Unit

    override fun play(sound: GameSoundDomain, step: Int, volume: Float) {
        volumes += volume
    }
}
