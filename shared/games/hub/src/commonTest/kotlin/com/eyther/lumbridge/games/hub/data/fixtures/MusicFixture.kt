package com.eyther.lumbridge.games.hub.data.fixtures

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain

class MusicFixture : GameMusicDataSource {
    override suspend fun run() = Unit

    override fun play(tune: GameTuneDomain?) = Unit

    override fun changeIntensity(intensity: Float) = Unit

    override fun hush() = Unit
}
