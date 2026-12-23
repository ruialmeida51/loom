package com.eyther.lumbridge.features.savings.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.launchWith
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.savings.domain.errors.SavingsError
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.usecase.AddSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.SetSavingsScheduleUseCase
import com.eyther.lumbridge.features.savings.presentation.mapper.toSavingsTextResource
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private const val TAG = "SavingsEntryFormScreenViewModel"

class SavingsEntryFormScreenViewModel(
    private val params: SavingsEntryFormScreenViewModelContract.Params,
    private val getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val addSavingsEntryUseCase: AddSavingsEntryUseCase,
    private val setSavingsScheduleUseCase: SetSavingsScheduleUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : SavingsEntryFormScreenViewModelContract() {
    private data class InnerInputState(
        val memberId: String,
        val happenedOn: LocalDate,
        val amount: String = "",
        val monthly: Boolean = false,
        val note: String = "",
    )

    // The same id on every try, so a lost answer never counts the money twice.
    private val entryId = newId()
    private val inputState = MutableStateFlow(
        InnerInputState(memberId = context.userId, happenedOn = today(context.timeZone)),
    )
    private val mutableState = MutableStateFlow(
        SavingsEntryFormState(
            userId = context.userId,
            currency = context.currency,
            today = today(context.timeZone),
            takingOut = params.takingOut,
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    memberId = input.memberId,
                    happenedOn = input.happenedOn,
                    amount = input.amount,
                    monthly = input.monthly,
                    note = input.note,
                )
            }
        }
        .launchWith(viewModelScope) { state -> loadForm(state = state) }
    override val state = mutableState.asStateFlow()

    override fun onAmountChanged(value: String) {
        logManager.debug(TAG, "📝 onAmountChanged()")

        changeInput { it.copy(amount = value) }
    }

    override fun onAmountPicked(amountMinor: Long) {
        logManager.debug(TAG, "📝 onAmountPicked()")

        val amount = MoneyDomain(minorUnits = amountMinor, currency = context.currency)
        changeInput { it.copy(amount = amount.inputText()) }
    }

    override fun onMemberChanged(value: String) {
        logManager.debug(TAG, "📝 onMemberChanged()")

        changeInput { it.copy(memberId = value) }
    }

    override fun onDateChanged(value: LocalDate) {
        logManager.debug(TAG, "📝 onDateChanged()")

        changeInput { it.copy(happenedOn = value) }
    }

    override fun onMonthlyChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onMonthlyChanged()")

        changeInput { it.copy(monthly = value) }
    }

    override fun onNoteChanged(value: String) {
        logManager.debug(TAG, "📝 onNoteChanged()")

        changeInput { it.copy(note = value.take(SavingsEntryDomain.MAX_NOTE_LENGTH)) }
    }

    override fun onSave() {
        logManager.debug(TAG, "📝 onSave()")

        val current = state.value
        val amount = current.signedMinor ?: return
        if (!current.canSave) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = safeCall {
                addSavingsEntryUseCase(
                    entry = SavingsEntryDomain(
                        id = entryId,
                        goalId = params.goalId,
                        memberId = current.memberId,
                        amountMinor = amount,
                        note = current.note,
                        happenedOn = current.happenedOn,
                    ),
                )
                    .getOrThrow()
                if (current.canRepeat && current.monthly)
                    setSavingsScheduleUseCase(goalId = params.goalId, amountMinor = amount)
                        .getOrThrow()
            }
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

    private suspend fun loadForm(state: MutableStateFlow<SavingsEntryFormState>) {
        val result = safeCall {
            delayAtLeast {
                val members = getMembersStreamUseCase(householdId = context.id).first().getOrThrow()
                val goal = getSavingsGoalsStreamUseCase()
                    .first()
                    .getOrThrow()
                    .firstOrNull { it.id == params.goalId }
                    ?: throw SavingsError.NotFound()
                goal to members
            }
        }
        state.update { oldState ->
            when (result) {
                is AppResult.Success -> {
                    val (goal, members) = result.value
                    oldState.copy(
                        goal = goal,
                        members = members.toImmutableList(),
                        loading = false,
                        error = null,
                    )
                }
                is AppResult.Failure ->
                    oldState.copy(
                        loading = false,
                        error = result.error.toSavingsTextResource(),
                    )
            }
        }
    }
}
