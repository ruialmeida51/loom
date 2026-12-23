package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import kotlinx.coroutines.flow.StateFlow

abstract class NestGuardScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<NestGuardState>

    // Null until the save has been read. The board draws from it directly.
    abstract val battle: StateFlow<NestBattle?>

    /** Moves the game on by [seconds] of real time. */
    abstract fun advance(seconds: Float)

    /** Works out what happened while no page of the game was open. */
    abstract fun onShown()

    abstract fun onHidden()

    abstract fun onAwayCollected()

    abstract fun onStoryTapped(lines: Int)

    abstract fun onStorySkipped()

    abstract fun onBigMove(hero: HeroDomain)

    abstract fun onLevelUp(hero: HeroDomain)

    abstract fun onHeroMoved(hero: HeroDomain, spot: SpotDomain)

    abstract fun onHelper(helper: HelperDomain)

    abstract fun onHelperLater(later: Boolean)

    abstract fun onMended(fix: HouseFixDomain)

    abstract fun onTwist(twist: TwistDomain)

    abstract fun onSpringClean()

    abstract fun onClimb(climbing: Boolean)

    abstract fun onTrick(trick: TrickDomain)

    abstract fun onGear(hero: HeroDomain, gear: GearDomain)

    abstract fun onSpeed()
}
