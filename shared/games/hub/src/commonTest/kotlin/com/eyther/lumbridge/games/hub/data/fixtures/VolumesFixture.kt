package com.eyther.lumbridge.games.hub.data.fixtures

import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlinx.coroutines.flow.MutableStateFlow

class VolumesFixture : GameVolumesDataSource {
    override val volumes = MutableStateFlow(GameVolumesDomain())

    override suspend fun load() = Unit

    override suspend fun change(volumes: GameVolumesDomain) {
        this.volumes.value = volumes
    }
}
