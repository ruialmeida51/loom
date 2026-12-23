package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource

class TurnSoundUseCase(private val gameSoundsDataSource: GameSoundsDataSource) {
    suspend operator fun invoke(on: Boolean) = gameSoundsDataSource.turn(on = on)
}
