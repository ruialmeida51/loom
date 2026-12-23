package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate

abstract class SavingsEntryFormScreenViewModelContract : LoomViewModel() {
    sealed interface RedirectTo {
        @Stable data object Saved : RedirectTo
    }

    data class Params(val goalId: String, val takingOut: Boolean)

    abstract val state: StateFlow<SavingsEntryFormState>

    abstract fun onAmountChanged(value: String)

    abstract fun onAmountPicked(amountMinor: Long)

    abstract fun onMemberChanged(value: String)

    abstract fun onDateChanged(value: LocalDate)

    abstract fun onMonthlyChanged(value: Boolean)

    abstract fun onNoteChanged(value: String)

    abstract fun onSave()

    abstract fun onRetry()

    abstract fun onDismissError()

    abstract fun onNavigationHandled()
}
