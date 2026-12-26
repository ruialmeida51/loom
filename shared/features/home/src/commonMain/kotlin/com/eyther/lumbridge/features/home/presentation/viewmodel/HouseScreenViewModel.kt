package com.eyther.lumbridge.features.home.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeBalanceStreamUseCase
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HouseScreenViewModelContract
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HouseState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseActivityStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone

private const val TAG = "HouseScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class HouseScreenViewModel(
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val getHomeBalanceStreamUseCase: GetHomeBalanceStreamUseCase,
    private val getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
    private val getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
    private val getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
    private val getHouseActivityStreamUseCase: GetHouseActivityStreamUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : HouseScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private val mutableState = MutableStateFlow(
        HouseState(
            userId = context.userId,
            currency = context.currency,
            timeZone = TimeZone.of(context.timeZone),
            today = today(context.timeZone),
        ),
    )
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getMembersStreamUseCase(householdId = context.id, includeInactive = true)
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                members = result.value,
                                loading = false,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getHomeBalanceStreamUseCase() }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                balances = result.value,
                            )
                        // The amounts are extra here; Money reports what went wrong with them.
                        is AppResult.Failure -> this
                    }
                }
        }
        // Each tile only glances at its feature, which reports its own problems when opened.
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getDinnerBookStreamUseCase() }
                .updateState(state) { result ->
                    copy(
                        dinner = result.getOrNull() ?: dinner,
                    )
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getSavingsGoalsStreamUseCase() }
                .updateState(state) { result ->
                    copy(
                        goals = result.getOrNull() ?: goals,
                    )
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getWishlistsStreamUseCase() }
                .updateState(state) { result ->
                    copy(
                        wishlists = result.getOrNull() ?: wishlists,
                    )
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getHouseActivityStreamUseCase() }
                .updateState(state) { result ->
                    copy(
                        activity = result.getOrNull() ?: activity,
                    )
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        val today = today(context.timeZone)
        mutableState.update { oldState ->
            oldState.copy(
                today = today,
                refreshing = true,
                loadError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }
}
