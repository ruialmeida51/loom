package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlinx.coroutines.flow.Flow

class GetGameVolumesStreamUseCase(private val gameVolumesDataSource: GameVolumesDataSource) {
    operator fun invoke(): Flow<GameVolumesDomain> = gameVolumesDataSource.volumes
}
