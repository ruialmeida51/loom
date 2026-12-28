package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource

class FeelMusicUseCase(private val gameMusicDataSource: GameMusicDataSource) {
    /** @param intensity from 0, calm, to 1. */
    operator fun invoke(intensity: Float) = gameMusicDataSource.feel(intensity = intensity)
}
