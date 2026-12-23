package com.eyther.lumbridge.features.household.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.launchWith
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdPeopleUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsUseCase
import com.eyther.lumbridge.features.household.presentation.mapper.toHouseholdTextResource
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdScreenViewModelContract
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update

private const val TAG = "HouseholdScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class HouseholdScreenViewModel(
    private val params: HouseholdScreenViewModelContract.Params,
    private val getHouseholdsUseCase: GetHouseholdsUseCase,
    private val getHouseholdsStreamUseCase: GetHouseholdsStreamUseCase,
    private val getHouseholdPeopleUseCase: GetHouseholdPeopleUseCase,
    private val logManager: LogManager,
) : HouseholdScreenViewModelContract() {

    private val peopleRequests = MutableStateFlow(0)
    private val mutableState = MutableStateFlow(HouseholdState(userId = params.userId))
        .launchWith(viewModelScope) { state -> loadHouseholds(state = state) }
        // Picks up this app's later changes (such as a new household picture) silently.
        .observeWith(viewModelScope) { state ->
            getHouseholdsStreamUseCase().updateState(state) { result ->
                when (result) {
                    is AppResult.Success -> copy(
                        items = result.value,
                    )
                    is AppResult.Failure -> this
                }
            }
        }
        // Names are read again each time the chooser opens, so a new arrival shows up.
        .observeWith(viewModelScope) { state ->
            combine(
                state.map { current -> current.items.map { it.id } }.distinctUntilChanged(),
                peopleRequests,
            ) { householdIds, _ -> householdIds }
                .mapLatest { householdIds -> getHouseholdPeopleUseCase(householdIds) }
                .updateState(state) { found ->
                    copy(
                        people = people + found,
                    )
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
            )
        }
    }

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.loading || state.value.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                error = null,
            )
        }
        launch { loadHouseholds(state = mutableState) }
    }

    override fun onChooserOpened() {
        logManager.debug(TAG, "📝 onChooserOpened()")

        peopleRequests.update { it + 1 }
        mutableState.update { oldState ->
            oldState.copy(
                showChooser = true,
            )
        }
        if (!state.value.loading && !state.value.refreshing)
            launch { loadHouseholds(state = mutableState) }
    }

    override fun onChooserClosed() {
        logManager.debug(TAG, "📝 onChooserClosed()")

        mutableState.update { oldState ->
            oldState.copy(
                showChooser = false,
            )
        }
    }

    private suspend fun loadHouseholds(state: MutableStateFlow<HouseholdState>) {
        val result = if (state.value.loading || state.value.refreshing) {
            delayAtLeast { getHouseholdsUseCase() }
        } else {
            getHouseholdsUseCase()
        }
        state.update { oldState ->
            when (result) {
                is AppResult.Success ->
                    oldState.copy(
                        items = result.value,
                        loading = false,
                        refreshing = false,
                        error = null,
                    )
                is AppResult.Failure ->
                    oldState.copy(
                        loading = false,
                        refreshing = false,
                        error = result.error.toHouseholdTextResource(),
                    )
            }
        }
    }
}
