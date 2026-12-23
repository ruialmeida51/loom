package com.eyther.lumbridge.features.admin.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminHealthUseCase
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminStatisticsUseCase
import com.eyther.lumbridge.features.admin.presentation.mapper.toAdminTextResource
import com.eyther.lumbridge.features.admin.presentation.model.AdminTabUi
import com.eyther.lumbridge.features.admin.presentation.viewmodel.contracts.AdminScreenViewModelContract
import com.eyther.lumbridge.features.admin.presentation.viewmodel.contracts.AdminState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update

private const val TAG = "AdminScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class AdminScreenViewModel(
    private val getAdminStatisticsUseCase: GetAdminStatisticsUseCase,
    private val getAdminHealthUseCase: GetAdminHealthUseCase,
    private val logManager: LogManager,
) : AdminScreenViewModelContract() {

    private data class Report(
        val statistics: AppResult<AdminStatisticsDomain>,
        val health: AppResult<AdminHealthDomain>,
    )

    private val refreshRequests = MutableStateFlow(0)
    private val mutableState = MutableStateFlow(AdminState())
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .mapLatest {
                    // A quiet reload when the page opens again needs no minimum.
                    if (state.value.loading || state.value.refreshing) delayAtLeast { loadReport() }
                    else loadReport()
                }
                .updateState(state) { report ->
                    val error = report.statistics.errorOrNull() ?: report.health.errorOrNull()
                    copy(
                        statistics = report.statistics.getOrNull() ?: statistics,
                        health = report.health.getOrNull() ?: health,
                        refreshing = false,
                        loadError = error?.toAdminTextResource(),
                    )
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onTabSelected(tab: AdminTabUi) {
        logManager.debug(TAG, "📝 onTabSelected(tab($tab))")

        mutableState.update { oldState ->
            oldState.copy(
                tab = tab,
            )
        }
    }

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                loadError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    private suspend fun loadReport(): Report = coroutineScope {
        val statistics = async { getAdminStatisticsUseCase() }
        val health = async { getAdminHealthUseCase() }
        Report(statistics = statistics.await(), health = health.await())
    }
}
