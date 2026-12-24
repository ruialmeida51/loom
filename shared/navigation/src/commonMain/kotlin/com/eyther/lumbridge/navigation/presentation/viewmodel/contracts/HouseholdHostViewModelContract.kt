package com.eyther.lumbridge.navigation.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class HouseholdHostViewModelContract : LoomViewModel() {
    /** A page inside another tab, which that tab opens and then reports as handled. */
    sealed interface RedirectTo {
        @Stable data object Tasks : RedirectTo

        @Stable data class Money(val accountId: String) : RedirectTo

        @Stable data class Balances(val accountId: String) : RedirectTo

        @Stable data class Bills(val accountId: String) : RedirectTo

        @Stable data object Dinner : RedirectTo

        @Stable data object Savings : RedirectTo

        @Stable data object Wishlists : RedirectTo
    }

    abstract val state: StateFlow<HouseholdHostState>

    abstract fun onOpenDinner()

    /** Opens the regular bills of the everyday account, which is the one Home tells about. */
    abstract fun onOpenBills()

    abstract fun onNavigationHandled()
}
