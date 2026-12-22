package com.eyther.lumbridge.features.home.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import kotlinx.coroutines.flow.StateFlow

abstract class HomeScreenViewModelContract : LoomViewModel() {

    abstract val state: StateFlow<HomeState>

    abstract fun onRetry()

    abstract fun onCompleteTask(taskId: String)

    abstract fun onTickItem(item: ShoppingItemDomain)

    abstract fun onUndo()

    abstract fun onDismissUndo()


    abstract fun onTasksErrorDismissed()

    abstract fun onShoppingErrorDismissed()

    abstract fun onFeedErrorDismissed()

    abstract fun onBalanceErrorDismissed()
}
