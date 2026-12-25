package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.launchWith
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.viewmodel.SavedDraft
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountFormDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseGuestDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RemoveAccountGuestUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveAccountGuestUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SelectExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.people_left
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable

private const val TAG = "ExpenseAccountFormScreenViewModel"

class ExpenseAccountFormScreenViewModel(
    private val params: ExpenseAccountFormScreenViewModelContract.Params,
    private val getExpenseAccountFormUseCase: GetExpenseAccountFormUseCase,
    private val saveExpenseAccountUseCase: SaveExpenseAccountUseCase,
    private val selectExpenseAccountUseCase: SelectExpenseAccountUseCase,
    private val saveAccountGuestUseCase: SaveAccountGuestUseCase,
    private val removeAccountGuestUseCase: RemoveAccountGuestUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
    savedStateHandle: SavedStateHandle,
) : ExpenseAccountFormScreenViewModelContract() {
    @Serializable
    private data class InnerInputState(
        val name: String = "",
        val currency: String,
        val icon: ExpenseAccountIconDomain = ExpenseAccountIconDomain.TRAVEL,
        val selected: Set<String> = emptySet(),
        val draftGuests: List<GuestDraft> = emptyList(),
    ) {
        val guests: List<ExpenseGuestDomain>
            get() = draftGuests.map { ExpenseGuestDomain(id = it.id, name = it.name) }
    }

    @Serializable
    private data class GuestDraft(val id: String, val name: String)

    private val inputState = MutableStateFlow(InnerInputState(currency = context.currency))
    private val savedDraft = SavedDraft(
        savedStateHandle = savedStateHandle,
        serializer = InnerInputState.serializer(),
        followingFields = setOf(InnerInputState::selected),
        currentInput = { inputState.value },
    )
    private val accountId = params.accountId ?: savedDraft.newRecordId()
    private val lookUpId: String? = if (savedDraft.isRestored) accountId else params.accountId
    private val mutableState = MutableStateFlow(
        ExpenseAccountFormState(
            userId = context.userId,
            currency = context.currency,
            redirectTo = if (savedDraft.wasSaved) RedirectTo.Saved(accountId) else null,
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    name = input.name,
                    currency = input.currency,
                    icon = input.icon,
                    selected = input.selected,
                    guests = account?.activeGuests ?: input.guests,
                )
            }
        }
        .launchWith(viewModelScope) { state ->
            if (!savedDraft.wasSaved) loadInitialData(state = state)
        }
    override val state = mutableState.asStateFlow()

    override fun onNameChanged(value: String) {
        logManager.debug(TAG, "📝 onNameChanged()")

        inputState.update { oldState ->
            oldState.copy(
                name = value,
            )
        }
    }

    override fun onCurrencyChanged(value: String) {
        logManager.debug(TAG, "📝 onCurrencyChanged()")

        if (state.value.account == null)
            inputState.update { oldState ->
                oldState.copy(
                    currency = value,
                )
            }
    }

    override fun onIconChanged(value: ExpenseAccountIconDomain) {
        logManager.debug(TAG, "📝 onIconChanged()")

        inputState.update { oldState ->
            oldState.copy(
                icon = value,
            )
        }
    }

    override fun onParticipantToggled(id: String) {
        logManager.debug(TAG, "📝 onParticipantToggled(id($id))")

        if (state.value.account != null || id == context.userId) return
        inputState.update { oldState ->
            oldState.copy(
                selected = if (id in oldState.selected) {
                    oldState.selected - id
                } else {
                    oldState.selected + id
                },
            )
        }
    }

    override fun onGuestAdded(name: String) {
        logManager.debug(TAG, "📝 onGuestAdded()")

        if (!state.value.canAddGuest) return
        val guest = ExpenseGuestDomain(id = newId(), name = name.trim())
        val account = state.value.account
        if (account == null && !guest.hasValidName()) return
        if (account == null) {
            inputState.update { oldState ->
                oldState.copy(
                    draftGuests = oldState.draftGuests +
                        GuestDraft(id = guest.id, name = guest.name),
                )
            }
            return
        }
        saveGuest(id = guest.id) { saveAccountGuestUseCase(account = account, guest = guest) }
    }

    override fun onGuestRenamed(id: String, name: String) {
        logManager.debug(TAG, "📝 onGuestRenamed(id($id))")

        val account = state.value.account
        if (account == null) {
            inputState.update { oldState ->
                oldState.copy(
                    draftGuests = oldState.draftGuests.map { guest ->
                        val renamed = ExpenseGuestDomain(id = id, name = name)
                        if (guest.id == id && renamed.hasValidName()) {
                            GuestDraft(id = id, name = name.trim())
                        } else {
                            guest
                        }
                    },
                )
            }
            return
        }
        val guest = account.guests.firstOrNull { it.id == id } ?: return
        if (guest.name == name.trim()) return
        saveGuest(id = id) {
            saveAccountGuestUseCase(account = account, guest = guest.copy(name = name))
        }
    }

    override fun onGuestRemoved(id: String) {
        logManager.debug(TAG, "📝 onGuestRemoved(id($id))")

        val account = state.value.account
        if (account == null) {
            inputState.update { oldState ->
                oldState.copy(
                    draftGuests = oldState.draftGuests.filterNot { it.id == id },
                )
            }
            return
        }
        val guest = account.guests.firstOrNull { it.id == id } ?: return
        saveGuest(id = id) { removeAccountGuestUseCase(account = account, guest = guest) }
    }

    private fun saveGuest(id: String, call: suspend () -> AppResult<ExpenseAccountDomain>) {
        if (state.value.guestBusyId != null) return
        mutableState.update { oldState ->
            oldState.copy(
                guestBusyId = id,
                error = null,
            )
        }
        launch {
            val result = call()
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            guestBusyId = null,
                            account = result.value,
                            guests = result.value.activeGuests,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            guestBusyId = null,
                            error = result.error.toExpensesTextResource(),
                        )
                }
            }
        }
    }

    override fun onSave() {
        logManager.debug(TAG, "📝 onSave()")

        if (!state.value.canSave) return
        val input = inputState.value
        val before = state.value.account
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = safeCall {
                val account = before?.copy(name = input.name)
                    ?: ExpenseAccountDomain(
                        id = accountId,
                        name = input.name,
                        currency = input.currency,
                        memberIds = input.selected,
                        createdBy = context.userId,
                    )
                val saved = saveExpenseAccountUseCase(
                    account = account,
                    newIcon = if (input.icon == before?.displayIcon) null else input.icon,
                    newGuests = if (before == null) input.guests else emptyList(),
                )
                    .getOrThrow()
                selectExpenseAccountUseCase(id = saved.id).getOrThrow()
                saved.id
            }
            if (result is AppResult.Success) savedDraft.markSaved()
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            redirectTo = RedirectTo.Saved(accountId = result.value),
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            error = result.error.toExpensesTextResource(),
                        )
                }
            }
        }
    }

    override fun onRetry() {
        logManager.debug(TAG, "📝 onRetry()")

        launch { loadInitialData(state = mutableState) }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
            )
        }
    }

    private suspend fun loadInitialData(state: MutableStateFlow<ExpenseAccountFormState>) {
        when (val result = getExpenseAccountFormUseCase(
            id = lookUpId,
            mayBeMissing = params.accountId == null,
        )) {
            is AppResult.Success -> {
                val data = result.value
                // An earlier save did arrive. What it can't change any more, such as who is in
                // it, is shown on the account itself.
                if (params.accountId == null && data.account != null) {
                    state.update { oldState ->
                        oldState.copy(
                            redirectTo = RedirectTo.AlreadySaved(accountId = data.account.id),
                        )
                    }
                    return
                }
                openForm(data = data, state = state)
                state.update { oldState ->
                    oldState.copy(
                        account = data.account,
                        members = data.members,
                        guests = data.account?.activeGuests ?: inputState.value.guests,
                        guestsEnabled = data.guestsEnabled,
                        loading = false,
                        error = null,
                    )
                }
            }
            is AppResult.Failure ->
                state.update { oldState ->
                    oldState.copy(
                        loading = false,
                        error = result.error.toExpensesTextResource(),
                    )
                }
        }
    }

    private fun openForm(
        data: ExpenseAccountFormDomain,
        state: MutableStateFlow<ExpenseAccountFormState>,
    ) {
        val account = data.account
        val initial = account?.toInput() ?: newInput(data = data)
        val draft = savedDraft
            .openOnce(recordId = accountId, isNew = account == null, initial = initial)
            ?: return
        val memberIds = data.members.map { it.id }.toSet() + initial.selected
        val selected = draft.input.selected.filter { it in memberIds }.toSet()
        inputState.value = draft.input.copy(selected = selected)
        state.update { oldState ->
            oldState.copy(
                notice = if (selected != draft.input.selected) {
                    TextResource.Resource(Res.string.people_left)
                } else {
                    draft.notice
                },
            )
        }
    }

    private fun newInput(data: ExpenseAccountFormDomain): InnerInputState =
        InnerInputState(
            currency = context.currency,
            selected = data.members.map { it.id }.toSet(),
        )

    // In a fixed order, so the same people always read the same.
    private fun ExpenseAccountDomain.toInput(): InnerInputState =
        InnerInputState(
            name = name.trim(),
            currency = currency,
            icon = displayIcon,
            selected = memberIds.sorted().toSet(),
        )

    override fun onNavigationHandled() {
        logManager.debug(TAG, "📝 onNavigationHandled()")

        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = null,
            )
        }
    }
}
