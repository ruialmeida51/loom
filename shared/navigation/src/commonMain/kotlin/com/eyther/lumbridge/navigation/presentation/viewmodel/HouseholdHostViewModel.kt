package com.eyther.lumbridge.navigation.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostState
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostViewModelContract
import com.eyther.lumbridge.navigation.push.domain.model.PushDestinationDomain
import com.eyther.lumbridge.navigation.push.domain.usecase.ClearPendingPushUseCase
import com.eyther.lumbridge.navigation.push.domain.usecase.GetPendingPushStreamUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update

private const val TAG = "HouseholdHostViewModel"

/** Which page of another tab to open, asked for by a notification or from Home. */
class HouseholdHostViewModel(
    private val getPendingPushStreamUseCase: GetPendingPushStreamUseCase,
    private val clearPendingPushUseCase: ClearPendingPushUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : HouseholdHostViewModelContract() {
    private val mutableState = MutableStateFlow(HouseholdHostState())
        .observeWith(viewModelScope) { state ->
            // One for another home waits until that home is open.
            getPendingPushStreamUseCase()
                .filterNotNull()
                .filter { it.householdId == context.id }
                .updateState(state) { push ->
                    copy(
                        redirectTo = push.toRedirect(),
                    )
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onOpenDinner() {
        logManager.debug(TAG, "📝 onOpenDinner()")

        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = RedirectTo.Dinner,
            )
        }
    }

    override fun onOpenBills() {
        logManager.debug(TAG, "📝 onOpenBills()")

        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = RedirectTo.Bills(accountId = context.id),
            )
        }
    }

    override fun onOpenSavedExpense(
        accountId: String,
        expenseId: String,
        photoMayBeMissing: Boolean,
    ) {
        logManager.debug(TAG, "📝 onOpenSavedExpense(expenseId($expenseId))")

        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = RedirectTo.SavedExpense(
                    accountId = accountId,
                    expenseId = expenseId,
                    photoMayBeMissing = photoMayBeMissing,
                ),
            )
        }
    }

    override fun onNavigationHandled() {
        logManager.debug(TAG, "📝 onNavigationHandled()")

        // What was asked for on Home leaves a notification waiting for its own home.
        if (!state.value.redirectTo.isFromHome()) clearPendingPushUseCase()
        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = null,
            )
        }
    }

    private fun RedirectTo?.isFromHome(): Boolean =
        this is RedirectTo.Dinner ||
            this is RedirectTo.Bills ||
            this is RedirectTo.SavedExpense

    private fun PushDestinationDomain.toRedirect(): RedirectTo =
        when (this) {
            is PushDestinationDomain.Money -> RedirectTo.Money(accountId = accountId ?: context.id)
            is PushDestinationDomain.Balances ->
                RedirectTo.Balances(accountId = accountId ?: context.id)
            is PushDestinationDomain.Tasks -> RedirectTo.Tasks
            is PushDestinationDomain.Savings -> RedirectTo.Savings
            is PushDestinationDomain.Wishlists -> RedirectTo.Wishlists
        }
}
