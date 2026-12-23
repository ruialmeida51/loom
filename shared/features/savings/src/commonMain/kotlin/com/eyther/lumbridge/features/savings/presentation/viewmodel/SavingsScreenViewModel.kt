package com.eyther.lumbridge.features.savings.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.StopSavingsScheduleUseCase
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_entry_deleted
import com.eyther.lumbridge.features.savings.generated.resources.savings_goal_deleted
import com.eyther.lumbridge.features.savings.generated.resources.savings_goal_saved
import com.eyther.lumbridge.features.savings.generated.resources.savings_money_added
import com.eyther.lumbridge.features.savings.generated.resources.savings_money_taken
import com.eyther.lumbridge.features.savings.generated.resources.savings_schedule_stopped
import com.eyther.lumbridge.features.savings.presentation.mapper.toSavingsTextResource
import com.eyther.lumbridge.features.savings.presentation.model.SavingsDeletionUi
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

private const val TAG = "SavingsScreenViewModel"

/** The goals and one opened goal share this, so both always show the same count. */
@OptIn(ExperimentalCoroutinesApi::class)
class SavingsScreenViewModel(
    private val getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val deleteSavingsGoalUseCase: DeleteSavingsGoalUseCase,
    private val deleteSavingsEntryUseCase: DeleteSavingsEntryUseCase,
    private val stopSavingsScheduleUseCase: StopSavingsScheduleUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : SavingsScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        SavingsState(
            userId = context.userId,
            currency = context.currency,
            today = today(context.timeZone),
        ),
    )
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getSavingsGoalsStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .onEach { showToday(state = state) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                goals = result.value.toImmutableList(),
                                loading = false,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toSavingsTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getMembersStreamUseCase(householdId = context.id) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                members = result.value.toImmutableList(),
                            )
                        // Names are extra here; the people themselves are House's to report.
                        is AppResult.Failure -> this
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        showToday(state = mutableState)
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                loadError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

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

    override fun onDeleteGoal(goal: SavingsGoalDomain) {
        logManager.debug(TAG, "📝 onDeleteGoal(goal(${goal.id}))")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = SavingsDeletionUi.Goal(goal = goal),
                deleteError = null,
            )
        }
    }

    override fun onDeleteEntry(entry: SavingsEntryDomain) {
        logManager.debug(TAG, "📝 onDeleteEntry(entry(${entry.id}))")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = SavingsDeletionUi.Entry(entry = entry),
                deleteError = null,
            )
        }
    }

    override fun onConfirmDelete() {
        logManager.debug(TAG, "📝 onConfirmDelete()")

        val deleting = state.value.deleting ?: return
        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                deleteError = null,
            )
        }
        launch {
            val result = when (deleting) {
                is SavingsDeletionUi.Goal -> deleteSavingsGoalUseCase(goal = deleting.goal)
                is SavingsDeletionUi.Entry -> deleteSavingsEntryUseCase(entry = deleting.entry)
            }
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            deleting = null,
                            deletedGoalId = when (deleting) {
                                is SavingsDeletionUi.Goal -> deleting.goal.id
                                is SavingsDeletionUi.Entry -> oldState.deletedGoalId
                            },
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            deleteError = result.error.toSavingsTextResource(),
                        )
                }
            }
            if (result is AppResult.Success)
                showFeedback(
                    when (deleting) {
                        is SavingsDeletionUi.Goal -> Res.string.savings_goal_deleted
                        is SavingsDeletionUi.Entry -> Res.string.savings_entry_deleted
                    },
                )
        }
    }

    override fun onDismissDelete() {
        logManager.debug(TAG, "📝 onDismissDelete()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = null,
                deleteError = null,
            )
        }
    }

    override fun onStopSchedule(goalId: String) {
        logManager.debug(TAG, "📝 onStopSchedule(goalId($goalId))")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                scheduleError = null,
            )
        }
        launch {
            val result = stopSavingsScheduleUseCase(goalId = goalId)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            scheduleError = result.error.toSavingsTextResource(),
                        )
                }
            }
            if (result is AppResult.Success) showFeedback(Res.string.savings_schedule_stopped)
        }
    }

    override fun onDismissScheduleError() {
        logManager.debug(TAG, "📝 onDismissScheduleError()")

        mutableState.update { oldState ->
            oldState.copy(
                scheduleError = null,
            )
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    /** The page may stay open past midnight. */
    private fun showToday(state: MutableStateFlow<SavingsState>) {
        val today = today(context.timeZone)
        state.update { oldState ->
            oldState.copy(
                today = today,
            )
        }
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
