package com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlinx.coroutines.flow.StateFlow

abstract class GamesHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<GamesHostState>

    abstract fun onVolumesChanged(volumes: GameVolumesDomain)

    /** @param tune nothing stops the music. */
    abstract fun onTuneChanged(tune: GameTuneDomain?)

    /** @param intensity of the music, from 0, calm, to 1. */
    abstract fun onIntensityChanged(intensity: Float)

    /** @param step how far up the scale, from 0. */
    abstract fun play(sound: GameSoundDomain, step: Int, volume: Float)
}
