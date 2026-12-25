package com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import kotlinx.coroutines.flow.StateFlow

abstract class StormHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<StormState>

    abstract fun onHero(hero: StormHeroDomain)

    abstract fun onBright(bright: Boolean)

    abstract fun onWalksAlone(walksAlone: Boolean)

    abstract fun onUpgrade(upgrade: StormUpgradeDomain)

    abstract fun onUpgradesTakenBack()

    /** Carries on with the night that was left, if there is one. */
    abstract fun onNightOpened()

    /** Starts over. What the night before it brought in is kept. */
    abstract fun onNewNight()

    abstract fun onPaused(paused: Boolean)

    /**
     * The night is off the screen and kept as it is, to carry on later.
     *
     * @param leaving somebody went to another page. A phone that was turned shows this one again.
     */
    abstract fun onNightHidden(leaving: Boolean)

    abstract fun onPick(pick: StormPickDomain)

    abstract fun onSwapPicks()

    abstract fun onSkipPicks()

    abstract fun onChestClosed()

    abstract fun onNoDawn()

    abstract fun onBed()

    /** The board moved on, with a finger pointing [way], or null when nobody touches it. */
    abstract fun advance(seconds: Float, way: StormWay?)
}
