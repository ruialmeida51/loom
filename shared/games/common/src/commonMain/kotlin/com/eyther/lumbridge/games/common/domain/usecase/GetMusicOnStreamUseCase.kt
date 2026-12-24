package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import kotlinx.coroutines.flow.Flow

class GetMusicOnStreamUseCase(private val gameMusicDataSource: GameMusicDataSource) {
    operator fun invoke(): Flow<Boolean> = gameMusicDataSource.on
}
