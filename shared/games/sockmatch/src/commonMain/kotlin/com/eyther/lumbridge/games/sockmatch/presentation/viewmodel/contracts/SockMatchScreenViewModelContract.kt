package com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import kotlinx.coroutines.flow.StateFlow

abstract class SockMatchScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<SockMatchState>

    /** What the board has not shown yet. */
    abstract fun takeNews(): List<SockNewsDomain>

    /** Carries on with a pile left half done unless it is to be [fresh]. */
    abstract fun onOpened(endless: Boolean, fresh: Boolean)

    abstract fun onTaken(id: Int)

    abstract fun onUndo()

    abstract fun onHelper(helper: SockHelperDomain)

    abstract fun onCatPoked()

    abstract fun onBought(thing: LaunderetteThingDomain)
}
