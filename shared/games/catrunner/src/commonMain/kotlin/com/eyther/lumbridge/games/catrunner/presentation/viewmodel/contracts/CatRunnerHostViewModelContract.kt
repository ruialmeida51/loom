package com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import kotlinx.coroutines.flow.StateFlow

abstract class CatRunnerHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<CatRunnerState>

    abstract fun onStarted()

    /** Runs on for [seconds] and says what happened. Called for every frame. */
    abstract fun advance(seconds: Float): List<RunNewsDomain>

    abstract fun onPress()

    abstract fun onRelease()

    /** The app went away in the middle of a run. */
    abstract fun onPaused()

    /** Goes home. What the cat has so far counts. */
    abstract fun onLeft()

    /** Runs there from now on. */
    abstract fun onPlace(place: PlaceDomain)

    /** Buys the next level. */
    abstract fun onUpgrade(upgrade: UpgradeDomain)

    /** Buys them, or sends them out next. */
    abstract fun onRunner(runner: RunnerDomain)

    /** Buys it, or puts it on or takes it off. */
    abstract fun onDisguise(disguise: DisguiseDomain)
}
