package com.eyther.lumbridge.navigation.presentation.viewmodel

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.PortalHostViewModelContract.RedirectTo
import com.eyther.lumbridge.navigation.push.data.CommonPendingPushDataSource
import com.eyther.lumbridge.navigation.push.data.PendingPush
import com.eyther.lumbridge.navigation.push.domain.usecase.GetPendingPushStreamUseCase
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PortalHostViewModelTest {
    @AfterTest
    fun forgetTheNotification() {
        PendingPush.clear()
    }

    @Test
    fun aNotificationBringsItsOpenHomeForwardAndKeepsWaiting() = runTest {
        withPortal { viewModel ->
            viewModel.onHouseholdOpened(householdId = HOME)
            PendingPush.open(householdId = HOME, route = "money")
            runCurrent()
            assertEquals(RedirectTo.Household, viewModel.state.value.redirectTo)

            viewModel.onNavigationHandled()
            runCurrent()
            assertNull(viewModel.state.value.redirectTo)
            assertNotNull(PendingPush.destination.value)
        }
    }

    @Test
    fun aNotificationForAnotherHomeWaitsUntilThatHomeIsOpen() = runTest {
        withPortal { viewModel ->
            viewModel.onHouseholdOpened(householdId = HOME)
            PendingPush.open(householdId = OTHER_HOME, route = "money")
            runCurrent()
            assertNull(viewModel.state.value.redirectTo)

            viewModel.onHouseholdOpened(householdId = OTHER_HOME)
            runCurrent()
            assertEquals(RedirectTo.Household, viewModel.state.value.redirectTo)
        }
    }

    @Test
    fun nothingComesForwardWithoutAHomeOrANotification() = runTest {
        withPortal { viewModel ->
            runCurrent()
            assertNull(viewModel.state.value.redirectTo)
            PendingPush.open(householdId = HOME, route = "money")
            runCurrent()
            assertNull(viewModel.state.value.redirectTo)
        }
    }

    private suspend fun TestScope.withPortal(
        block: suspend TestScope.(viewModel: PortalHostViewModel) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val viewModel = PortalHostViewModel(
            getPendingPushStreamUseCase = GetPendingPushStreamUseCase(
                CommonPendingPushDataSource(),
            ),
            logManager = LogManager(),
        )
        store.put("portal", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            block(viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private companion object {
        const val HOME = "00000000-0000-4000-8000-000000000001"
        const val OTHER_HOME = "00000000-0000-4000-8000-000000000002"
    }
}
