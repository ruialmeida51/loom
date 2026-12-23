package com.eyther.lumbridge.features.home.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class HouseScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<HouseState>

    abstract fun onRefresh()
}
