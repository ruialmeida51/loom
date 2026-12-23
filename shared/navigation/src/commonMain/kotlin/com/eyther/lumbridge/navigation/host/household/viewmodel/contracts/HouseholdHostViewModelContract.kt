package com.eyther.lumbridge.navigation.host.household.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class HouseholdHostViewModelContract : LoomViewModel() {
    /** A page inside another tab, which that tab opens and then reports as handled. */
    sealed interface RedirectTo {
        data object Tasks : RedirectTo

        data class Money(val accountId: String) : RedirectTo

        data class Balances(val accountId: String) : RedirectTo

        data object Dinner : RedirectTo

        data object Savings : RedirectTo

        data object Wishlists : RedirectTo
    }

    abstract val state: StateFlow<HouseholdHostState>

    abstract fun onOpenDinner()

    abstract fun onNavigationHandled()
}
