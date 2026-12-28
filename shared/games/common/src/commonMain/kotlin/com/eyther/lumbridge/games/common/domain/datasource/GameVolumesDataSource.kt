package com.eyther.lumbridge.games.common.domain.datasource

import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlinx.coroutines.flow.StateFlow

/** How loud the games are on this phone. */
interface GameVolumesDataSource {
    val volumes: StateFlow<GameVolumesDomain>

    suspend fun load()

    suspend fun change(volumes: GameVolumesDomain)
}
