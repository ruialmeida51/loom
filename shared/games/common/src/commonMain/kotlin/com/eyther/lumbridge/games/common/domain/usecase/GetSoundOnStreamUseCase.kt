package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import kotlinx.coroutines.flow.Flow

class GetSoundOnStreamUseCase(private val gameSoundsDataSource: GameSoundsDataSource) {
    operator fun invoke(): Flow<Boolean> = gameSoundsDataSource.on
}
