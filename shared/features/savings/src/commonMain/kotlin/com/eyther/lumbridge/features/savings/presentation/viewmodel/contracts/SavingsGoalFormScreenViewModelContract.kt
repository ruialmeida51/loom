package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.savings.domain.model.SavingsIconDomain
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate

abstract class SavingsGoalFormScreenViewModelContract : LoomViewModel() {
    sealed interface RedirectTo {
        @Stable data object Saved : RedirectTo
    }

    /** @param goalId Null for a new goal. */
    data class Params(val goalId: String?)

    abstract val state: StateFlow<SavingsGoalFormState>

    abstract fun onNameChanged(value: String)

    abstract fun onAmountChanged(value: String)

    abstract fun onIconChanged(value: SavingsIconDomain)

    abstract fun onMonthChanged(value: LocalDate?)

    abstract fun onRemindChanged(value: Boolean)

    abstract fun onSave()

    abstract fun onRetry()

    abstract fun onDismissError()

    abstract fun onNavigationHandled()
}
