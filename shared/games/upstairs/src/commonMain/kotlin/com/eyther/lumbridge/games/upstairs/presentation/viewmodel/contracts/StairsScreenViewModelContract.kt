package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import kotlinx.coroutines.flow.StateFlow

abstract class StairsScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<StairsState>

    /** Counts a played hand on by [seconds] of real time. */
    abstract fun advance(seconds: Float)

    abstract fun onHeroPicked(hero: HeroDomain)

    abstract fun onQuickChanged(quick: Boolean)

    abstract fun onSorted()

    abstract fun onClimbStarted()

    abstract fun onDailyClimbStarted()

    abstract fun onCarriedOn()

    /** Goes back to the menu. A hand that is still being counted is played all the same. */
    abstract fun onLeft()

    abstract fun onCardPicked(id: Int)

    abstract fun onPlayed()

    abstract fun onSwapped()

    abstract fun onCountingSkipped()

    abstract fun onTreatUsed(treat: TreatDomain)

    abstract fun onCollected()

    abstract fun onCharmBought(charm: CharmDomain)

    abstract fun onTreatBought(treat: TreatDomain)

    abstract fun onPractised(kind: HandKindDomain)

    abstract fun onLookedAgain()

    abstract fun onCharmSold(charm: CharmDomain)

    abstract fun onCharmMoved(charm: CharmDomain, places: Int)

    abstract fun onSneaked()

    abstract fun onWentUp()

    abstract fun onKeptGoing()

    abstract fun onWentToBed()
}
