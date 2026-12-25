package com.eyther.lumbridge.features.savings.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.savings.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.savings.data.fixtures.SavingsFixture
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsScheduleDomain
import com.eyther.lumbridge.features.savings.domain.usecase.AddSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.SaveSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsEntryFormScreenViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsGoalFormScreenViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalFormScreenViewModelContract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

/** What the savings forms keep when the system closes the app in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class SavingsDraftRestoreTest {
    private val japan = SavingsGoalDomain(id = "japan", name = "Japan", version = 1)
    private val source = SavingsFixture(goals = listOf(japan))
    private val store = ViewModelStore()
    private val phone = SavedStateHandle()

    @Test
    fun aGoalThatHadBeenSavedIsCorrected() = draftTest {
        val before = goalForm(phone)
        before.onNameChanged("Kayak ")
        runCurrent()
        before.onSave()
        runCurrent()
        val sent = assertNotNull(source.sentGoal)

        val stillNew = goalForm(closeApp())
        assertNull(stillNew.state.value.redirectTo)
        assertEquals("Kayak ", stillNew.state.value.name)

        source.goals = listOf(japan, sent.copy(name = "Boat", version = 2))
        val after = goalForm(closeApp())
        assertNull(after.state.value.redirectTo)
        assertNotNull(after.state.value.notice)
        after.onSave()
        runCurrent()
        assertEquals("Kayak", source.sentGoal?.name?.trim())
        assertEquals(sent.id, source.sentGoal?.id)
        assertEquals(2, source.sentGoal?.version)
    }

    @Test
    fun moneyThatHadBeenSavedKeepsItsMonthlyAmount() = draftTest {
        val before = entryForm(phone)
        before.onAmountChanged("50")
        before.onMonthlyChanged(true)
        runCurrent()
        before.onSave()
        runCurrent()
        val (sent, _) = source.added.single()

        val schedule = SavingsScheduleDomain(
            goalId = "japan",
            memberId = "you",
            amountMinor = 5000,
            nextOn = LocalDate(2030, 1, 1),
        )
        source.goals = listOf(
            japan.copy(entries = listOf(sent), schedules = listOf(schedule)),
        )
        val after = entryForm(closeApp())
        assertNull(after.state.value.redirectTo)
        after.onMonthlyChanged(false)
        runCurrent()
        assertTrue(after.state.value.canRepeat, "It can be turned on again")
        after.onMonthlyChanged(true)
        after.onAmountChanged("60")
        runCurrent()
        assertEquals(6000, after.state.value.savedAfterMinor, "It replaces the first try")
        after.onSave()
        runCurrent()
        val (corrected, monthly) = source.added.last()
        assertEquals(sent.id, corrected.id)
        assertEquals(6000, corrected.amountMinor)
        assertTrue(monthly, "Leaving it out would stop the amount the first try started")
    }

    private fun TestScope.goalForm(
        savedStateHandle: SavedStateHandle,
    ): SavingsGoalFormScreenViewModel =
        load(
            SavingsGoalFormScreenViewModel(
                params = SavingsGoalFormScreenViewModelContract.Params(goalId = null),
                getSavingsGoalsStreamUseCase = GetSavingsGoalsStreamUseCase(source),
                getMembersStreamUseCase = members,
                saveSavingsGoalUseCase = SaveSavingsGoalUseCase(source),
                context = context,
                logManager = LogManager(),
                savedStateHandle = savedStateHandle,
            ),
            state = { it.state },
        )

    private fun TestScope.entryForm(
        savedStateHandle: SavedStateHandle,
    ): SavingsEntryFormScreenViewModel =
        load(
            SavingsEntryFormScreenViewModel(
                params = SavingsEntryFormScreenViewModelContract.Params(
                    goalId = "japan",
                    takingOut = false,
                ),
                getSavingsGoalsStreamUseCase = GetSavingsGoalsStreamUseCase(source),
                getMembersStreamUseCase = members,
                addSavingsEntryUseCase = AddSavingsEntryUseCase(source, context),
                context = context,
                logManager = LogManager(),
                savedStateHandle = savedStateHandle,
            ),
            state = { it.state },
        )

    private fun <T : ViewModel> TestScope.load(
        viewModel: T,
        state: (viewModel: T) -> StateFlow<*>,
    ): T {
        store.put("form ${loaded++}", viewModel)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            state(viewModel).collect()
        }
        advanceTimeBy(FIRST_LOAD)
        runCurrent()
        return viewModel
    }

    private fun closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )

    private fun draftTest(test: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        source.result = AppResult.Failure(CommonError.NoConnection())
        try {
            test()
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private var loaded = 0
    private val members = GetMembersStreamUseCase(MembersFixture(names = listOf("you", "alex")))
    private val context = HouseholdContextDomain(
        id = "home",
        userId = "you",
        name = "Home",
        currency = "EUR",
        timeZone = "Europe/Lisbon",
    )

    private companion object {
        const val FIRST_LOAD = 300L
    }
}
