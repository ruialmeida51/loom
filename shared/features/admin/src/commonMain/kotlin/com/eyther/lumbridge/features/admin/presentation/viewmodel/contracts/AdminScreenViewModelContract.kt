package com.eyther.lumbridge.features.admin.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.admin.presentation.model.AdminTabUi
import kotlinx.coroutines.flow.StateFlow

abstract class AdminScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<AdminState>

    abstract fun onTabSelected(tab: AdminTabUi)

    abstract fun onRefresh()
}
