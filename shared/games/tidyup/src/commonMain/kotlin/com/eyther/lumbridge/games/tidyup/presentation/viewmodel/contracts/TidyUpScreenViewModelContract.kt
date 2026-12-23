package com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyNewsDomain
import kotlinx.coroutines.flow.StateFlow

abstract class TidyUpScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<TidyUpState>

    /** What the board has not shown yet. */
    abstract fun takeNews(): List<TidyNewsDomain>

    /** Carries on with the one left half done, or opens the next. */
    abstract fun onOpened(wall: Boolean)

    abstract fun onMessedUp()

    abstract fun onMove(move: TidyMoveDomain)

    abstract fun onFindTaken()

    abstract fun onAskedBram()

    /** The doors have closed on a finished cupboard. On the long wall the next one follows. */
    abstract fun onShut()
}
