package com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class GamesOverviewHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<GamesOverviewHostState>

    abstract fun onRefresh()

    abstract fun onSoundTurned()

    abstract fun onMusicTurned()
}
