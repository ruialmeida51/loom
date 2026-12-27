package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.launchWith
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.viewmodel.SavedDraft
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsActionDomain
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsEventDomain
import com.eyther.lumbridge.features.analytics.domain.usecase.TrackAnalyticsEventUseCase
import com.eyther.lumbridge.features.expenses.domain.errors.RecurringExpenseError
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseFormDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.ControlRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.people_left
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormState
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.draft.ExpenseSplitSelectionSerializer
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.draft.PayingDraft
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

private const val TAG = "RecurringExpenseFormScreenViewModel"

/** A schedule draft is independent of generated expenses and transient split/date pickers. */
class RecurringExpenseFormScreenViewModel(
    private val params: RecurringExpenseFormScreenViewModelContract.Params,
    private val getRecurringExpenseFormUseCase: GetRecurringExpenseFormUseCase,
    private val saveRecurringExpenseUseCase: SaveRecurringExpenseUseCase,
    private val controlRecurringExpenseUseCase: ControlRecurringExpenseUseCase,
    private val deleteRecurringExpenseUseCase: DeleteRecurringExpenseUseCase,
    private val trackAnalyticsEventUseCase: TrackAnalyticsEventUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
    savedStateHandle: SavedStateHandle,
) : RecurringExpenseFormScreenViewModelContract() {
    @Serializable
    private data class InnerInputState(
        val title: String = "",
        val amount: String = "",
        val paidBy: String = "",
        val nextOn: LocalDate? = null,
        @Serializable(with = ExpenseSplitSelectionSerializer::class)
        val split: ExpenseSplitSelectionDomain =
            ExpenseSplitSelectionDomain(ExpenseSplitMethodDomain.AMOUNTS, emptySet()),
    )

    private val inputState = MutableStateFlow(InnerInputState())
    private val savedDraft = SavedDraft(
        savedStateHandle = savedStateHandle,
        serializer = InnerInputState.serializer(),
        linkedFields = listOf(setOf(InnerInputState::amount, InnerInputState::split)),
        currentInput = { inputState.value },
    )
    private val mutableState = MutableStateFlow(
        RecurringExpenseFormState(
            userId = context.userId,
            redirectTo = if (savedDraft.wasSaved) RedirectTo.Saved else null,
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    title = input.title,
                    amount = input.amount,
                    paidBy = input.paidBy,
                    nextOn = input.nextOn,
                    split = input.split,
                )
            }
        }
        .launchWith(viewModelScope) { state ->
            if (!savedDraft.wasSaved) loadForm(state = state)
        }
    override val state = mutableState.asStateFlow()

    override fun onTitleChanged(value: String) {
        logManager.debug(TAG, "📝 onTitleChanged()")

        if (state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                title = value,
            )
        }
    }

    override fun onAmountChanged(value: String) {
        logManager.debug(TAG, "📝 onAmountChanged()")

        if (state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                amount = value,
            )
        }
    }

    override fun onPayerChanged(value: String) {
        logManager.debug(TAG, "📝 onPayerChanged()")

        if (state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                paidBy = value,
            )
        }
    }

    override fun onDateChanged(value: LocalDate) {
        logManager.debug(TAG, "📝 onDateChanged()")

        if (state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                nextOn = value,
            )
        }
    }

    override fun onSplitConfirmed(value: ExpenseSplitSelectionDomain) {
        logManager.debug(TAG, "📝 onSplitConfirmed()")

        if (state.value.busy) return
        inputState.update { oldState ->
            oldState.copy(
                split = value,
            )
        }
    }

    override fun onSave() {
        logManager.debug(TAG, "📝 onSave()")

        if (!state.value.canSave) return
        val rule = state.value.rule ?: return
        val currency = state.value.currency
        val input = inputState.value
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = safeCall {
                val amount = MoneyDomain.parse(text = input.amount, currency = currency).minorUnits
                val changed = rule.copy(
                    title = input.title,
                    amountMinor = amount,
                    paidBy = input.paidBy,
                    nextOn = input.nextOn ?: throw RecurringExpenseError.InvalidDate(),
                    shares = ExpenseSplitDomain.resolve(
                        amountMinor = amount,
                        selection = input.split,
                    ),
                    splitMethod = input.split.method,
                    splitValues = input.split.values,
                )
                saveRecurringExpenseUseCase(rule = changed).getOrThrow()
            }
            if (result is AppResult.Success) savedDraft.markSaved()
            takeLatestIfChanged(result = result, before = rule)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success -> oldState.copy(
                        busy = false,
                        redirectTo = RedirectTo.Saved,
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

    override fun onPauseToggled() {
        logManager.debug(TAG, "📝 onPauseToggled()")

        val rule = state.value.rule ?: return
        if (!state.value.canEdit) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = controlRecurringExpenseUseCase(
                rule = rule,
                action = if (rule.active) {
                    RecurringExpenseActionDomain.PAUSE
                } else {
                    RecurringExpenseActionDomain.RESUME
                },
            )
            takeLatestIfChanged(result = result, before = rule)
            if (result is AppResult.Success) {
                followBill(before = rule, after = result.value)
                trackAnalyticsEventUseCase(
                    event = AnalyticsEventDomain.ActionCompleted(
                        action = AnalyticsActionDomain.RECURRING_EXPENSE_UPDATED,
                    ),
                )
            }
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success -> oldState.copy(
                        busy = false,
                        rule = result.value,
                    )
                    is AppResult.Failure -> oldState.copy(
                        busy = false,
                        error = result.error.toExpensesTextResource(),
                    )
                }
            }
        }
    }

    /** A bill somebody else changed meanwhile is taken as it is now, so trying again can work. */
    private suspend fun takeLatestIfChanged(
        result: AppResult<*>,
        before: RecurringExpenseDomain,
    ) {
        if (result.errorOrNull() !is RecurringExpenseError.Changed) return
        val latest = getRecurringExpenseFormUseCase(
            id = params.ruleId,
            accountId = params.accountId,
        )
        if (latest !is AppResult.Success) return
        followBill(before = before, after = latest.value.rule)
        val typed = inputState.value
        val present = typed.amongMembers(data = latest.value)
        inputState.value = present
        mutableState.update { oldState ->
            oldState.copy(
                notice = if (present != typed) {
                    TextResource.Resource(Res.string.people_left)
                } else {
                    oldState.notice
                },
                rule = latest.value.rule,
                actorIsOwner = latest.value.actorIsOwner,
                account = latest.value.account,
                members = latest.value.members.toImmutableList(),
            )
        }
    }

    /** What nobody touched in the form moves along with the bill; what was typed stays. */
    private fun followBill(before: RecurringExpenseDomain, after: RecurringExpenseDomain) {
        val shown = before.toInput(currency = state.value.currency)
        val latest = after.toInput(currency = state.value.currency)
        inputState.update { oldState ->
            // The split is worked out from the amount, so they only move together.
            val sameMoney = oldState.amount == shown.amount && oldState.split == shown.split
            oldState.copy(
                title = if (oldState.title == shown.title) latest.title else oldState.title,
                amount = if (sameMoney) latest.amount else oldState.amount,
                split = if (sameMoney) latest.split else oldState.split,
                paidBy = if (oldState.paidBy == shown.paidBy) latest.paidBy else oldState.paidBy,
                nextOn = if (oldState.nextOn == shown.nextOn) latest.nextOn else oldState.nextOn,
            )
        }
        savedDraft.startFrom(initial = latest)
    }

    override fun onDeleteRequested() {
        logManager.debug(TAG, "📝 onDeleteRequested()")

        if (state.value.busy || !state.value.canDelete) return
        showDeletion(show = true)
    }

    override fun onDeleteDismissed() {
        logManager.debug(TAG, "📝 onDeleteDismissed()")

        if (!state.value.busy) showDeletion(show = false)
    }

    private fun showDeletion(show: Boolean) {
        mutableState.update { oldState ->
            oldState.copy(
                showsDeletion = show,
                deleteError = null,
            )
        }
    }

    override fun onDeleteConfirmed() {
        logManager.debug(TAG, "📝 onDeleteConfirmed()")

        val rule = state.value.rule ?: return
        if (state.value.busy || !state.value.showsDeletion) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                deleteError = null,
            )
        }
        launch {
            val result = deleteRecurringExpenseUseCase(rule = rule)
            if (result is AppResult.Success) savedDraft.markSaved()
            takeLatestIfChanged(result = result, before = rule)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success -> oldState.copy(
                        busy = false,
                        showsDeletion = false,
                        redirectTo = RedirectTo.Deleted,
                    )
                    is AppResult.Failure -> oldState.copy(
                        busy = false,
                        deleteError = result.error.toExpensesTextResource(),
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

    private suspend fun loadForm(state: MutableStateFlow<RecurringExpenseFormState>) {
        when (
            val result = delayAtLeast {
                getRecurringExpenseFormUseCase(id = params.ruleId, accountId = params.accountId)
            }
        ) {
            is AppResult.Success -> {
                val data = result.value
                openForm(data = data, state = state)
                state.update { oldState ->
                    oldState.copy(
                        rule = data.rule,
                        actorIsOwner = data.actorIsOwner,
                        account = data.account,
                        members = data.members.toImmutableList(),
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
        data: RecurringExpenseFormDomain,
        state: MutableStateFlow<RecurringExpenseFormState>,
    ) {
        val initial = data.rule.toInput(currency = data.account.currency)
        val draft = savedDraft
            .openOnce(recordId = data.rule.id, isNew = false, initial = initial)
            ?: return
        val present = draft.input.amongMembers(data = data)
        inputState.value = present
        state.update { oldState ->
            oldState.copy(
                notice = if (present != draft.input) {
                    TextResource.Resource(Res.string.people_left)
                } else {
                    draft.notice
                },
            )
        }
    }

    /** Without anybody who left meanwhile, as they can no longer be unticked. */
    private fun InnerInputState.amongMembers(data: RecurringExpenseFormDomain): InnerInputState {
        val people = PayingDraft(paidBy = paidBy, split = split).among(
            memberIds = data.members.map { it.id }.toSet(),
            initial = PayingDraft(paidBy = data.rule.paidBy, split = data.rule.split),
        )
        return copy(paidBy = people.paidBy, split = people.split)
    }

    private fun RecurringExpenseDomain.toInput(currency: String): InnerInputState =
        InnerInputState(
            title = title.trim(),
            amount = MoneyDomain(minorUnits = amountMinor, currency = currency).inputText(),
            paidBy = paidBy,
            nextOn = nextOn,
            split = split,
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
