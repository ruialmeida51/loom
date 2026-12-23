package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import kotlinx.coroutines.flow.StateFlow

abstract class SavingsScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<SavingsState>

    abstract fun onRefresh()

    abstract fun onGoalSaved()

    abstract fun onMoneySaved(takenOut: Boolean)

    abstract fun onDeleteGoal(goal: SavingsGoalDomain)

    abstract fun onDeleteEntry(entry: SavingsEntryDomain)

    abstract fun onConfirmDelete()

    abstract fun onDismissDelete()

    abstract fun onStopSchedule(goalId: String)

    abstract fun onDismissScheduleError()

    abstract fun onFeedbackDismissed()
}
