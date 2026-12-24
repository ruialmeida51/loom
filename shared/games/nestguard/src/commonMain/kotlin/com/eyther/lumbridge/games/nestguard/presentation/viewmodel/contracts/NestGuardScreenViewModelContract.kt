package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestEffect
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlinx.coroutines.flow.StateFlow

abstract class NestGuardScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<NestGuardState>

    // Null while nothing is played. The board draws from it directly.
    abstract val battle: StateFlow<NestBattle?>

    /** Moves the game on by [seconds] of real time and tells what happened meanwhile. */
    abstract fun advance(seconds: Float): List<NestEffect>

    abstract fun onPlay(place: PlaceDomain)

    abstract fun onCarryOn()

    abstract fun onAgain()

    abstract fun onNext()

    abstract fun onLeft()

    abstract fun onStoryTapped(lines: Int)

    abstract fun onStorySkipped()

    abstract fun onNextWave()

    abstract fun onSpeed()

    abstract fun onPaused(paused: Boolean)

    /** A tap on the room itself. */
    abstract fun onBoardTapped(at: BoardSpot)

    abstract fun onSpotTapped(spot: Int)

    abstract fun onBuild(helper: HelperDomain)

    abstract fun onLevelUp()

    abstract fun onWay(way: WayDomain)

    abstract fun onSell()

    abstract fun onPowerTapped(power: PowerDomain)

    abstract fun onPowerDropped(power: PowerDomain, at: BoardSpot)

    /** For whoever cannot aim: it lands on the dust that got furthest. */
    abstract fun onPowerAtFront(power: PowerDomain)

    abstract fun onUpgrade(upgrade: UpgradeDomain)

    abstract fun onStarsTakenBack()
}
