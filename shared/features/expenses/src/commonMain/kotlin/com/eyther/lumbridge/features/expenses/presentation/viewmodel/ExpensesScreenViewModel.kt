package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "ExpensesScreenViewModel"
private const val SECTION_KEY = "money_section"

/** What only the overview has: which of its lists is open, and the accounts to choose from. */
class ExpensesScreenViewModel(
    private val logManager: LogManager,
    private val savedStateHandle: SavedStateHandle,
) : ExpensesScreenViewModelContract() {
    private val mutableState = MutableStateFlow(ExpensesState(section = restoredSection()))

    override val state = mutableState.asStateFlow()

    override fun onSectionSelected(section: MoneySectionUi) {
        logManager.debug(TAG, "📝 onSectionSelected(section($section))")

        savedStateHandle[SECTION_KEY] = section.name
        mutableState.update { oldState ->
            oldState.copy(
                section = section,
            )
        }
    }

    override fun onAccountsVisibilityChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onAccountsVisibilityChanged(value($value))")

        mutableState.update { oldState ->
            oldState.copy(
                showAccounts = value,
            )
        }
    }

    /** The section outlives the app being closed in the background, as the pages over it do. */
    private fun restoredSection(): MoneySectionUi {
        val name = savedStateHandle.get<String>(SECTION_KEY)
        return MoneySectionUi.entries.firstOrNull { it.name == name } ?: MoneySectionUi.EXPENSES
    }
}
