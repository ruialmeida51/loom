package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import kotlinx.coroutines.flow.StateFlow

abstract class SavingsGoalScreenViewModelContract : LoomViewModel() {
    sealed interface RedirectTo {
        @Stable data object Deleted : RedirectTo
    }

    data class Params(val goalId: String)

    abstract val state: StateFlow<SavingsGoalState>

    abstract fun onRefresh()

    abstract fun onDeleteGoal()

    abstract fun onOpenEntry(entry: SavingsEntryDomain)

    abstract fun onCloseEntry()

    abstract fun onDeleteEntry(entry: SavingsEntryDomain)

    abstract fun onConfirmDelete()

    abstract fun onDismissDelete()

    abstract fun onStopSchedule()

    abstract fun onDismissScheduleError()

    abstract fun onNavigationHandled()

    abstract fun onFeedbackDismissed()
}
