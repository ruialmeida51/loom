package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class MealsScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<MealsState>

    abstract fun onRefresh()
}
