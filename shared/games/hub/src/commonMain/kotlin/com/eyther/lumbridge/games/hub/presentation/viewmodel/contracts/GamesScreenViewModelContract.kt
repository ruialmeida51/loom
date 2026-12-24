package com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import kotlinx.coroutines.flow.StateFlow

abstract class GamesScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<GamesState>

    abstract fun onRefresh()

    abstract fun onSoundTurned()

    abstract fun onMusicTurned()

    /** The noises and the music together, from inside a game. */
    abstract fun onAllSoundTurned()

    /** @param music nothing stops the tune. */
    abstract fun onMusicChanged(music: GameMusicDomain?)

    /** @param step how far up the scale, from 0. */
    abstract fun play(sound: GameSoundDomain, step: Int, volume: Float)
}
