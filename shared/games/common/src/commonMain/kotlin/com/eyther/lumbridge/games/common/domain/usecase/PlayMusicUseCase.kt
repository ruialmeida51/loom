package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain

class PlayMusicUseCase(private val gameMusicDataSource: GameMusicDataSource) {
    /** @param music nothing stops the tune. */
    operator fun invoke(music: GameMusicDomain?) = gameMusicDataSource.play(music = music)
}
