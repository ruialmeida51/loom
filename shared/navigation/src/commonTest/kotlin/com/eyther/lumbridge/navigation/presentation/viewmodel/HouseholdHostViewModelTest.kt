package com.eyther.lumbridge.navigation.presentation.viewmodel

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.navigation.presentation.viewmodel.contracts.HouseholdHostViewModelContract.RedirectTo
import com.eyther.lumbridge.navigation.push.data.CommonPendingPushDataSource
import com.eyther.lumbridge.navigation.push.data.PendingPush
import com.eyther.lumbridge.navigation.push.domain.usecase.ClearPendingPushUseCase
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
class HouseholdHostViewModelTest {
    @AfterTest
    fun forgetTheNotification() {
        PendingPush.clear()
    }

    @Test
    fun aNotificationWaitsUntilItsPageIsOpen() = runTest {
        withHost { viewModel ->
            PendingPush.open(householdId = HOME, route = "insights")
            runCurrent()
            assertEquals(RedirectTo.Balances(accountId = HOME), viewModel.state.value.redirectTo)
            assertNotNull(PendingPush.destination.value)

            viewModel.onNavigationHandled()
            runCurrent()
            assertNull(viewModel.state.value.redirectTo)
            assertNull(PendingPush.destination.value)
        }
    }

    @Test
    fun aNotificationForAnotherHomeIsLeftForThatHome() = runTest {
        withHost { viewModel ->
            PendingPush.open(householdId = OTHER_HOME, route = "savings")
            runCurrent()

            assertNull(viewModel.state.value.redirectTo)
            assertNotNull(PendingPush.destination.value)

            viewModel.onOpenDinner()
            runCurrent()
            assertEquals(RedirectTo.Dinner, viewModel.state.value.redirectTo)
            viewModel.onNavigationHandled()
            runCurrent()
            assertNull(viewModel.state.value.redirectTo)
            assertNotNull(PendingPush.destination.value)
        }
    }

    @Test
    fun aBillOnHomeOpensTheEverydayAccountsBills() = runTest {
        withHost { viewModel ->
            PendingPush.open(householdId = OTHER_HOME, route = "savings")
            viewModel.onOpenBills()
            runCurrent()
            assertEquals(RedirectTo.Bills(accountId = HOME), viewModel.state.value.redirectTo)

            viewModel.onNavigationHandled()
            runCurrent()
            assertNull(viewModel.state.value.redirectTo)
            assertNotNull(PendingPush.destination.value)
        }
    }

    @Test
    fun anExpenseSavedFromHomeLeavesANotificationWaiting() = runTest {
        withHost { viewModel ->
            PendingPush.open(householdId = OTHER_HOME, route = "savings")
            viewModel.onOpenSavedExpense(
                accountId = HOME,
                expenseId = "fish",
                photoMayBeMissing = true,
            )
            runCurrent()
            assertEquals(
                RedirectTo.SavedExpense(
                    accountId = HOME,
                    expenseId = "fish",
                    photoMayBeMissing = true,
                ),
                viewModel.state.value.redirectTo,
            )
            viewModel.onNavigationHandled()
            runCurrent()
            assertNull(viewModel.state.value.redirectTo)
            assertNotNull(PendingPush.destination.value)
        }
    }

    @Test
    fun aNotificationNotShownYetOutlivesTheApp() {
        PendingPush.open(householdId = HOME, route = "money", accountId = OTHER_HOME)
        val waiting = PendingPush.destination.value
        val saved = PendingPush.saved()
        PendingPush.clear()
        assertEquals(emptyList(), PendingPush.saved(), "One that was shown never comes back")

        PendingPush.restore(saved = saved)
        assertEquals(waiting, PendingPush.destination.value)
        PendingPush.open(householdId = HOME, route = "tasks")
        val newer = PendingPush.destination.value
        PendingPush.restore(saved = saved)
        assertEquals(newer, PendingPush.destination.value)
        PendingPush.clear()
        PendingPush.restore(saved = emptyList())
        assertNull(PendingPush.destination.value)
    }

    @Test
    fun whatLoomCannotOpenIsIgnored() = runTest {
        PendingPush.open(householdId = HOME, route = "calendar")
        assertNull(PendingPush.destination.value)
        PendingPush.open(householdId = "home", route = "money")
        assertNull(PendingPush.destination.value)
    }

    private suspend fun TestScope.withHost(
        block: suspend TestScope.(viewModel: HouseholdHostViewModel) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val source = CommonPendingPushDataSource()
        val viewModel = HouseholdHostViewModel(
            getPendingPushStreamUseCase = GetPendingPushStreamUseCase(source),
            clearPendingPushUseCase = ClearPendingPushUseCase(source),
            context = context,
            logManager = LogManager(),
        )
        store.put("host", viewModel)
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

    private val context = HouseholdContextDomain(
        id = HOME,
        userId = "you",
        name = "Home",
        currency = "EUR",
        timeZone = "Europe/Lisbon",
    )

    private companion object {
        const val HOME = "00000000-0000-4000-8000-000000000001"
        const val OTHER_HOME = "00000000-0000-4000-8000-000000000002"
    }
}
