package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.expense_saved
import com.eyther.lumbridge.features.expenses.generated.resources.expense_saved_and_ticked
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.SavedExpenseState
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.SavedExpenseViewModelContract
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "SavedExpenseViewModel"

/** Says what the expense form saved, over whichever page comes after it. */
class SavedExpenseViewModel(
    private val logManager: LogManager,
) : SavedExpenseViewModelContract() {
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(SavedExpenseState())

    override val state = mutableState.asStateFlow()

    override fun onExpenseSaved(amount: String?, ticked: Int) {
        logManager.debug(TAG, "📝 onExpenseSaved(ticked($ticked))")

        if (amount == null) return
        mutableState.update { oldState ->
            oldState.copy(
                feedback = if (ticked == 0) {
                    TextResource.Resource(Res.string.expense_saved, listOf(amount))
                } else {
                    TextResource.Plural(
                        res = Res.plurals.expense_saved_and_ticked,
                        quantity = ticked,
                        args = listOf(amount, ticked),
                    )
                },
            )
        }
        feedbackJob?.cancel()
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            clearFeedback()
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun clearFeedback() {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = null,
            )
        }
    }
}
