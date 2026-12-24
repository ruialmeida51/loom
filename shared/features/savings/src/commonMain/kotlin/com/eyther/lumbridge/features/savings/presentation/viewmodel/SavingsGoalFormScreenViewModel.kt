package com.eyther.lumbridge.features.savings.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.launchWith
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.viewmodel.SavedDraft
import com.eyther.lumbridge.features.expenses.domain.model.toAmountInput
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.savings.domain.errors.SavingsError
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsIconDomain
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.SaveSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.presentation.mapper.toSavingsTextResource
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalFormState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

private const val TAG = "SavingsGoalFormScreenViewModel"

class SavingsGoalFormScreenViewModel(
    private val params: SavingsGoalFormScreenViewModelContract.Params,
    private val getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveSavingsGoalUseCase: SaveSavingsGoalUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
    savedStateHandle: SavedStateHandle,
) : SavingsGoalFormScreenViewModelContract() {
    @Serializable
    private data class InnerInputState(
        val name: String = "",
        val amount: String = "",
        val icon: SavingsIconDomain = SavingsIconDomain.TRIP,
        val targetMonth: LocalDate? = null,
        val remindMonthly: Boolean = true,
    )

    private val inputState = MutableStateFlow(InnerInputState())
    private val savedDraft = SavedDraft(
        savedStateHandle = savedStateHandle,
        serializer = InnerInputState.serializer(),
        currentInput = { inputState.value },
    )
    private val goalId: String = params.goalId ?: savedDraft.newRecordId()
    private val mutableState = MutableStateFlow(
        SavingsGoalFormState(
            currency = context.currency,
            today = today(context.timeZone),
            redirectTo = if (savedDraft.wasSaved) RedirectTo.Saved else null,
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    name = input.name,
                    amount = input.amount,
                    icon = input.icon,
                    targetMonth = input.targetMonth,
                    remindMonthly = input.remindMonthly,
                )
            }
        }
        .launchWith(viewModelScope) { state -> loadForm(state = state) }
    override val state = mutableState.asStateFlow()

    override fun onNameChanged(value: String) {
        logManager.debug(TAG, "📝 onNameChanged()")

        changeInput { it.copy(name = value.take(SavingsGoalDomain.MAX_NAME_LENGTH)) }
    }

    override fun onAmountChanged(value: String) {
        logManager.debug(TAG, "📝 onAmountChanged()")

        changeInput { it.copy(amount = value) }
    }

    override fun onIconChanged(value: SavingsIconDomain) {
        logManager.debug(TAG, "📝 onIconChanged()")

        changeInput { it.copy(icon = value) }
    }

    override fun onMonthChanged(value: LocalDate?) {
        logManager.debug(TAG, "📝 onMonthChanged()")

        changeInput { it.copy(targetMonth = value) }
    }

    override fun onRemindChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onRemindChanged()")

        changeInput { it.copy(remindMonthly = value) }
    }

    override fun onSave() {
        logManager.debug(TAG, "📝 onSave()")

        val goal = state.value.goal ?: return
        if (!state.value.canSave) return
        val target = state.value.targetMinor
        val input = inputState.value
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val changed = goal.copy(
                name = input.name,
                icon = input.icon,
                targetMinor = target,
                targetMonth = input.targetMonth,
                remindMonthly = input.remindMonthly,
            )
            savedDraft.markSaving(record = changed.toInput())
            val result = saveSavingsGoalUseCase(goal = changed)
            if (result is AppResult.Success) savedDraft.markSaved()
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            redirectTo = RedirectTo.Saved,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            error = result.error.toSavingsTextResource(),
                        )
                }
            }
        }
    }

    override fun onRetry() {
        logManager.debug(TAG, "📝 onRetry()")

        if (state.value.loading || state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                loading = true,
                error = null,
            )
        }
        launch { loadForm(state = mutableState) }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
            )
        }
    }

    override fun onNavigationHandled() {
        logManager.debug(TAG, "📝 onNavigationHandled()")

        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = null,
            )
        }
    }

    private fun changeInput(change: (input: InnerInputState) -> InnerInputState) {
        if (!state.value.busy) inputState.update(change)
    }

    private fun SavingsGoalDomain.toInput(): InnerInputState =
        InnerInputState(
            name = name.trim(),
            amount = targetMinor.toAmountInput(currency = context.currency),
            icon = icon,
            targetMonth = targetMonth,
            remindMonthly = remindMonthly,
        )

    private suspend fun loadForm(state: MutableStateFlow<SavingsGoalFormState>) {
        val blank = SavingsGoalDomain(id = goalId, name = "")
        // How many people could save only fills the hint, so a new goal never waits on it.
        val peopleCount = getMembersStreamUseCase(householdId = context.id)
            .first()
            .getOrNull()
            ?.count { it.active }
            ?: 1
        val result = if (params.goalId == null && !savedDraft.mayBeOnServer) {
            AppResult.Success(blank)
        } else {
            safeCall {
                delayAtLeast { getSavingsGoalsStreamUseCase().first().getOrThrow() }
                    .firstOrNull { it.id == goalId }
                    ?: if (params.goalId == null) blank else throw SavingsError.NotFound()
            }
        }
        when (result) {
            is AppResult.Success -> {
                val goal = result.value
                val draft = savedDraft.openOnce(
                    recordId = goalId,
                    isNew = goal.isNew,
                    initial = if (goal.isNew) InnerInputState() else goal.toInput(),
                )
                if (draft != null) inputState.value = draft.input
                state.update { oldState ->
                    oldState.copy(
                        goal = goal,
                        peopleCount = peopleCount,
                        loading = false,
                        error = null,
                        notice = if (draft == null) oldState.notice else draft.notice,
                        redirectTo = if (draft?.isSaved == true) {
                            RedirectTo.Saved
                        } else {
                            oldState.redirectTo
                        },
                    )
                }
            }
            is AppResult.Failure ->
                state.update { oldState ->
                    oldState.copy(
                        loading = false,
                        error = result.error.toSavingsTextResource(),
                    )
                }
        }
    }
}
