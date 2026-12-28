package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain

class PlayMusicUseCase(private val gameMusicDataSource: GameMusicDataSource) {
    /** @param tune nothing stops the music. */
    operator fun invoke(tune: GameTuneDomain?) = gameMusicDataSource.play(tune = tune)
}
