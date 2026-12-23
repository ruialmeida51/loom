package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import kotlinx.coroutines.flow.StateFlow

abstract class StairsScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<StairsState>

    // The board draws from it directly.
    abstract val fight: StateFlow<StairsFight?>

    /** Moves a fight on by [seconds] of real time. */
    abstract fun advance(seconds: Float)

    abstract fun onHeroPicked(hero: HeroDomain)

    abstract fun onCreaks()

    abstract fun onClimbStarted()

    abstract fun onDailyClimbStarted()

    abstract fun onCarriedOn()

    abstract fun onDoor(lane: Int)

    abstract fun onCardPlayed(index: Int, target: FightFoe?)

    abstract fun onTurnEnded()

    abstract fun onRewardTaken(card: CardDomain?)

    abstract fun onFound(keepsake: KeepsakeDomain)

    abstract fun onChosen(choice: Int)

    abstract fun onTeaDrunk()

    abstract fun onSharpenOpened()

    abstract fun onLoseCardOpened()

    abstract fun onSharpened(index: Int)

    abstract fun onCardLost(index: Int)

    abstract fun onNeverMind()

    abstract fun onBought(index: Int)

    abstract fun onRoomLeft()

    abstract fun onKeptGoing()

    abstract fun onWentToBed()
}
