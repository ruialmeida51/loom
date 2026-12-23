package com.eyther.lumbridge.features.dinner.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.presentation.mapper.toDinnerTextResource
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealsScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealsState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

private const val TAG = "MealsScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class MealsScreenViewModel(
    private val getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : MealsScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private val mutableState = MutableStateFlow(
        MealsState(today = today(context.timeZone)),
    )
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getDinnerBookStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .onEach { showToday(state = state) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                book = result.value,
                                loading = false,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toDinnerTextResource(),
                            )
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

    /** The page may stay open past midnight. */
    private fun showToday(state: MutableStateFlow<MealsState>) {
        val today = today(context.timeZone)
        state.update { oldState ->
            oldState.copy(
                today = today,
            )
        }
    }
}
