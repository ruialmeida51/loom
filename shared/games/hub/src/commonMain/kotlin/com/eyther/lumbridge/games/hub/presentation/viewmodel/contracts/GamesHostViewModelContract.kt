package com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlinx.coroutines.flow.StateFlow

abstract class GamesHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<GamesHostState>

    /** The volumes are shown over any game, and it stands still under them. */
    abstract fun onVolumesVisibilityChanged(visible: Boolean)

    abstract fun onVolumesChanged(volumes: GameVolumesDomain)

    /** @param tune null stops the music. */
    abstract fun onTuneChanged(tune: GameTuneDomain?)

    /** @param intensity of the music, from 0, calm, to 1. */
    abstract fun onIntensityChanged(intensity: Float)

    /** @param step how far up the scale, from 0. */
    abstract fun play(sound: GameSoundDomain, step: Int, volume: Float)
}
