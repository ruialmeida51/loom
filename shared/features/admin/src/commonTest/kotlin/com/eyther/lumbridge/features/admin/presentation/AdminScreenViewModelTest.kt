package com.eyther.lumbridge.features.admin.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.admin.domain.datasource.AdminDataSource
import com.eyther.lumbridge.features.admin.domain.errors.AdminError
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.domain.model.HouseholdUsageDomain
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminHealthUseCase
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminStatisticsUseCase
import com.eyther.lumbridge.features.admin.presentation.viewmodel.AdminScreenViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AdminScreenViewModelTest {

    private class AdminFixture : AdminDataSource {
        var statistics: AppResult<AdminStatisticsDomain> = AppResult.Success(
            AdminStatisticsDomain(
                people = 3,
                newPeople = 1,
                activePeople = 2,
                households = 1,
                newHouseholds = 0,
                householdMembers = 3,
                weeklyHouseholds = listOf(1),
                householdsUsing = HouseholdUsageDomain(
                    shopping = 1,
                    money = 0,
                    tasks = 0,
                    news = 0,
                ),
            ),
        )

        override suspend fun isAdmin(): AppResult<Boolean> = AppResult.Success(true)

        override suspend fun getStatistics() = statistics

        override suspend fun getHealth(): AppResult<AdminHealthDomain> =
            AppResult.Failure(AdminError.AccessDenied())
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun oneFailingHalfKeepsTheOtherAndSaysSo() = runTest {
        val viewModel = viewModel(AdminFixture())
        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(3L, state.statistics?.people)
        assertNull(state.health)
        assertNotNull(state.loadError)
        assertFalse(state.loading)
    }

    @Test
    fun aFailedRefreshKeepsTheNumbersOnScreen() = runTest {
        val fixture = AdminFixture()
        val viewModel = viewModel(fixture)
        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()

        fixture.statistics = AppResult.Failure(AdminError.AccessDenied())
        viewModel.onRefresh()
        advanceUntilIdle()

        assertEquals(3L, viewModel.state.value.statistics?.people)
        assertFalse(viewModel.state.value.refreshing)
    }

    private fun viewModel(dataSource: AdminDataSource) =
        AdminScreenViewModel(
            getAdminStatisticsUseCase = GetAdminStatisticsUseCase(adminDataSource = dataSource),
            getAdminHealthUseCase = GetAdminHealthUseCase(adminDataSource = dataSource),
            logManager = LogManager(),
        )
}
