package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain

class ChangeGameVolumesUseCase(private val gameVolumesDataSource: GameVolumesDataSource) {
    suspend operator fun invoke(volumes: GameVolumesDomain) =
        gameVolumesDataSource.change(volumes = volumes)
}
