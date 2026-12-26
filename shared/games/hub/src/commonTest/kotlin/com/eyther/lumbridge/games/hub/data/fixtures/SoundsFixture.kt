package com.eyther.lumbridge.games.hub.data.fixtures

import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import kotlinx.coroutines.flow.MutableStateFlow

class SoundsFixture : GameSoundsDataSource {
    private var muted = false
    override val on = MutableStateFlow(true)

    override suspend fun run() = Unit

    override suspend fun turn(on: Boolean) {
        this.on.value = on
        muted = false
    }

    override suspend fun mute() {
        muted = on.value
        on.value = false
    }

    override suspend fun unmute(): Boolean {
        val comesBack = muted
        if (comesBack) turn(on = true)
        return comesBack
    }

    override fun play(sound: GameSoundDomain, step: Int, volume: Float) = Unit
}
