package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain

class PlaySoundUseCase(
    private val gameVolumesDataSource: GameVolumesDataSource,
    private val gameSoundsDataSource: GameSoundsDataSource,
    private val gameMusicDataSource: GameMusicDataSource,
) {
    operator fun invoke(sound: GameSoundDomain, step: Int, volume: Float) {
        val loud = gameVolumesDataSource.volumes.value.effectsHeard
        if (loud <= 0) return
        if (sound.ends) gameMusicDataSource.hush()
        gameSoundsDataSource.play(sound = sound, step = step, volume = volume * loud)
    }
}
