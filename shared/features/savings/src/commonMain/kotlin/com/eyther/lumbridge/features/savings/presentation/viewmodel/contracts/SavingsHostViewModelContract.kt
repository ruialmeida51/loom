package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class SavingsHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<SavingsHostState>

    abstract fun onGoalSaved()

    abstract fun onMoneySaved(takenOut: Boolean)

    abstract fun onGoalDeleted()

    abstract fun onFeedbackDismissed()
}
