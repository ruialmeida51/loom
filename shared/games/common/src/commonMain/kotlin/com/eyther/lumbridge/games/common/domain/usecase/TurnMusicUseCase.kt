package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource

class TurnMusicUseCase(private val gameMusicDataSource: GameMusicDataSource) {
    suspend operator fun invoke(on: Boolean) = gameMusicDataSource.turn(on = on)
}
