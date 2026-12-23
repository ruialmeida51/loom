package com.eyther.lumbridge.features.savings.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_goal_deleted
import com.eyther.lumbridge.features.savings.generated.resources.savings_goal_saved
import com.eyther.lumbridge.features.savings.generated.resources.savings_money_added
import com.eyther.lumbridge.features.savings.generated.resources.savings_money_taken
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsHostState
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsHostViewModelContract
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

private const val TAG = "SavingsHostViewModel"

/** What a page says after it closed, shown over the page underneath. */
class SavingsHostViewModel(
    private val logManager: LogManager,
) : SavingsHostViewModelContract() {
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(SavingsHostState())

    override val state = mutableState.asStateFlow()

    override fun onGoalSaved() {
        logManager.debug(TAG, "📝 onGoalSaved()")

        showFeedback(Res.string.savings_goal_saved)
    }

    override fun onMoneySaved(takenOut: Boolean) {
        logManager.debug(TAG, "📝 onMoneySaved(takenOut($takenOut))")

        showFeedback(
            if (takenOut) Res.string.savings_money_taken else Res.string.savings_money_added,
        )
    }

    override fun onGoalDeleted() {
        logManager.debug(TAG, "📝 onGoalDeleted()")

        showFeedback(Res.string.savings_goal_deleted)
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun showFeedback(message: StringResource) {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = TextResource.Resource(message),
            )
        }
        feedbackJob?.cancel()
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            clearFeedback()
        }
    }

    private fun clearFeedback() {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = null,
            )
        }
    }
}
