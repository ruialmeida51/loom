package com.eyther.lumbridge.navigation.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.PortalHostState
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.PortalHostViewModelContract
import com.eyther.lumbridge.navigation.push.domain.usecase.GetPendingPushStreamUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update

private const val TAG = "PortalHostViewModel"

/** Brings the open household forward for its own notification; the household opens the page. */
class PortalHostViewModel(
    private val getPendingPushStreamUseCase: GetPendingPushStreamUseCase,
    private val logManager: LogManager,
) : PortalHostViewModelContract() {
    private data class InnerInputState(val householdId: String? = null)

    private val inputState = MutableStateFlow(InnerInputState())
    private val mutableState = MutableStateFlow(PortalHostState())
        .observeWith(viewModelScope) { state ->
            combine(getPendingPushStreamUseCase(), inputState) { push, input ->
                push != null && push.householdId == input.householdId
            }
                .filter { isForOpenHousehold -> isForOpenHousehold }
                .updateState(state) {
                    copy(
                        redirectTo = RedirectTo.Household,
                    )
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onHouseholdOpened(householdId: String?) {
        logManager.debug(TAG, "📝 onHouseholdOpened(householdId($householdId))")

        inputState.update { oldState ->
            oldState.copy(
                householdId = householdId,
            )
        }
    }

    override fun onNavigationHandled() {
        logManager.debug(TAG, "📝 onNavigationHandled()")

        // The notification keeps waiting: the household clears it once its page is open.
        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = null,
            )
        }
    }
}
