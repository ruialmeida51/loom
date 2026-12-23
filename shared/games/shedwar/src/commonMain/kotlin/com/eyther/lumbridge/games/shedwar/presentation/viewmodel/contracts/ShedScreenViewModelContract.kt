package com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import kotlinx.coroutines.flow.StateFlow

abstract class ShedScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<ShedState>

    // The board draws from it directly.
    abstract val battle: StateFlow<ShedBattle?>

    /** Moves the war on by [seconds] of real time. */
    abstract fun advance(seconds: Float)

    abstract fun onFeudStarted(feud: FeudDomain)

    abstract fun onStreetStarted()

    abstract fun onSent(role: RoleDomain)

    abstract fun onShelfBought()

    abstract fun onAgedUp()

    abstract fun onUnleashed()

    abstract fun onSpeed()
}
