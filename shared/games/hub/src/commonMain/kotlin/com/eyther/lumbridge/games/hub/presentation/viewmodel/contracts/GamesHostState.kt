package com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain

data class GamesHostState(
    val volumes: GameVolumesDomain = GameVolumesDomain(),
    val showVolumes: Boolean = false,
)
