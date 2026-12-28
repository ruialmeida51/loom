package com.eyther.lumbridge.features.shopping.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.receipt_saved
import com.eyther.lumbridge.features.shopping.generated.resources.receipt_saved_and_ticked
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingHostState
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingHostViewModelContract
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "ShoppingHostViewModel"

/** What scanning a receipt did, shown over the lists once its form has closed. */
class ShoppingHostViewModel(
    private val logManager: LogManager,
) : ShoppingHostViewModelContract() {
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(ShoppingHostState())

    override val state = mutableState.asStateFlow()

    override fun onReceiptSaved(amount: String?, ticked: Int) {
        logManager.debug(TAG, "📝 onReceiptSaved(ticked($ticked))")

        if (amount == null) return
        mutableState.update { oldState ->
            oldState.copy(
                feedback = if (ticked == 0) {
                    TextResource.Resource(Res.string.receipt_saved, listOf(amount))
                } else {
                    TextResource.Resource(
                        Res.string.receipt_saved_and_ticked,
                        listOf(amount, ticked),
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
