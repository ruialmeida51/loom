package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class SavingsScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<SavingsState>

    abstract fun onRefresh()
}
