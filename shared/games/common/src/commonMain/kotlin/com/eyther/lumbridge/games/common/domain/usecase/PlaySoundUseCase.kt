package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain

class PlaySoundUseCase(
    private val gameSoundsDataSource: GameSoundsDataSource,
    private val gameMusicDataSource: GameMusicDataSource,
) {
    operator fun invoke(sound: GameSoundDomain, step: Int, volume: Float) {
        if (sound.ends && gameSoundsDataSource.on.value) gameMusicDataSource.hush()
        gameSoundsDataSource.play(sound = sound, step = step, volume = volume)
    }
}
