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
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.usecase.AddSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.presentation.mapper.toSavingsTextResource
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

private const val TAG = "SavingsEntryFormScreenViewModel"

class SavingsEntryFormScreenViewModel(
    private val params: SavingsEntryFormScreenViewModelContract.Params,
    private val getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val addSavingsEntryUseCase: AddSavingsEntryUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
    savedStateHandle: SavedStateHandle,
) : SavingsEntryFormScreenViewModelContract() {
    @Serializable
    private data class InnerInputState(
        val memberId: String,
        val happenedOn: LocalDate,
        val amount: String = "",
        val monthly: Boolean = false,
        val note: String = "",
    )

    private val inputState = MutableStateFlow(newInput())
    private val savedDraft = SavedDraft(
        savedStateHandle = savedStateHandle,
        serializer = InnerInputState.serializer(),
        // An entry is only ever added, so trying again sends all of it as it was typed.
        linkedFields = listOf(
            setOf(
                InnerInputState::memberId,
                InnerInputState::happenedOn,
                InnerInputState::amount,
                InnerInputState::monthly,
                InnerInputState::note,
            ),
        ),
        currentInput = { inputState.value },
    )

    // The same id on every try, so a lost answer never counts the money twice.
    private val entryId = savedDraft.newRecordId()
    private val mutableState = MutableStateFlow(
        SavingsEntryFormState(
            userId = context.userId,
            currency = context.currency,
            today = today(context.timeZone),
            takingOut = params.takingOut,
            redirectTo = if (savedDraft.wasSaved) RedirectTo.Saved else null,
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

        changeInput { it.copy(amount = amountMinor.toAmountInput(currency = context.currency)) }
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
        val input = inputState.value
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            savedDraft.markSaving(record = input)
            val result = addSavingsEntryUseCase(
                entry = SavingsEntryDomain(
                    id = entryId,
                    goalId = params.goalId,
                    memberId = current.memberId,
                    amountMinor = amount,
                    note = current.note,
                    happenedOn = current.happenedOn,
                ),
                monthly = current.canRepeat && current.monthly,
            )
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

    private fun newInput(): InnerInputState =
        InnerInputState(memberId = context.userId, happenedOn = today(context.timeZone))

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
        val draft = result.getOrNull()?.let { (goal, _) ->
            savedDraft.openOnce(
                recordId = entryId,
                isNew = goal.entries.none { it.id == entryId },
                initial = newInput(),
            )
        }
        if (draft != null) inputState.value = draft.input
        state.update { oldState ->
            when (result) {
                is AppResult.Success -> {
                    val (goal, members) = result.value
                    oldState.copy(
                        goal = goal,
                        members = members.toImmutableList(),
                        loading = false,
                        error = null,
                        redirectTo = if (draft?.isSaved == true) {
                            RedirectTo.Saved
                        } else {
                            oldState.redirectTo
                        },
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
