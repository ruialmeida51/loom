package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class PatternsScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<PatternsState>

    abstract fun onNextPage()

    abstract fun onPreviousPage()

    companion object {
        const val PAGE_SIZE = 6
    }
}
