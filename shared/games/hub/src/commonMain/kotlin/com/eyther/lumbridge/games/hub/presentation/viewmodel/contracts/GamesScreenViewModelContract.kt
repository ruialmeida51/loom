package com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import kotlinx.coroutines.flow.StateFlow

abstract class GamesScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<GamesState>

    abstract fun onRefresh()

    abstract fun onSoundTurned()

    /** @param step how far up the scale, from 0. */
    abstract fun play(sound: GameSoundDomain, step: Int, volume: Float)
}
