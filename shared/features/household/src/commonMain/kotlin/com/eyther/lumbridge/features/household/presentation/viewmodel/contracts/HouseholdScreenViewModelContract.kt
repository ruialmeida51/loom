package com.eyther.lumbridge.features.household.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class HouseholdScreenViewModelContract : LoomViewModel() {

    data class Params(val userId: String)

    abstract val state: StateFlow<HouseholdState>

    abstract fun onDismissError()

    abstract fun onRefresh()

    abstract fun onChooserOpened()

    abstract fun onChooserClosed()

}
