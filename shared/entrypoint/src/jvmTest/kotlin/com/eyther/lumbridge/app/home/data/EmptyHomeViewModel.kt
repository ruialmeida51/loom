package com.eyther.lumbridge.app.home.data

import com.eyther.lumbridge.features.home.domain.model.HomeShoppingDomain
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeScreenViewModelContract
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeState
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class EmptyHomeViewModel : HomeScreenViewModelContract() {
    private val mutableState =
        MutableStateFlow(
            HomeState(
                today = "2026-11-16",
                timeZone = "UTC",
                members = listOf(MemberDomain(id = "rui", name = "Rui", role = "owner")),
                taskItems = emptyList(),
                shoppingPreview = HomeShoppingDomain(items = emptyList(), started = false),
                feedItems = emptyList(),
                tasksLoading = false,
                shoppingLoading = false,
                feedLoading = false,
                balances = emptyMap(),
                balanceLoading = false,
                billLoading = false,
            ),
        )
    override val state = mutableState.asStateFlow()

    override fun onRetry() = Unit

    override fun onTasksErrorDismissed() = Unit

    override fun onShoppingErrorDismissed() = Unit

    override fun onFeedErrorDismissed() = Unit

    override fun onBalanceErrorDismissed() = Unit
}
