package com.eyther.lumbridge.navigation.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class PortalHostViewModelContract : LoomViewModel() {
    sealed interface RedirectTo {
        /** The open household, in front of You and the other pages over it. */
        @Stable data object Household : RedirectTo
    }

    abstract val state: StateFlow<PortalHostState>

    /** @param householdId Null while there is none. */
    abstract fun onHouseholdOpened(householdId: String?)

    abstract fun onNavigationHandled()
}
