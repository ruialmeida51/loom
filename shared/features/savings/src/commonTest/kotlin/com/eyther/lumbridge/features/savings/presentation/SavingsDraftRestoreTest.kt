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

/** What the savings forms keep when the system closes the app in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class SavingsDraftRestoreTest {
    private val japan = SavingsGoalDomain(id = "japan", name = "Japan", version = 1)
    private val source = SavingsFixture(goals = listOf(japan))
    private val store = ViewModelStore()
    private val phone = SavedStateHandle()

    @Test
    fun aGoalWhoseAnswerNeverCameIsDoneOnceItIsFound() = draftTest {
        val before = goalForm(phone)
        before.onNameChanged("Kayak ")
        runCurrent()
        before.onSave()
        runCurrent()
        val sent = assertNotNull(source.sentGoal)

        val stillNew = goalForm(closeApp())
        assertNull(stillNew.state.value.redirectTo)
        assertEquals("Kayak ", stillNew.state.value.name)

        source.goals = listOf(japan, sent.copy(version = 1))
        assertEquals(
            SavingsGoalFormScreenViewModelContract.RedirectTo.Saved,
            goalForm(closeApp()).state.value.redirectTo,
        )
    }

    @Test
    fun moneyWhoseAnswerNeverCameIsDoneOnceItIsFound() = draftTest {
        val before = entryForm(phone)
        before.onAmountChanged("50")
        runCurrent()
        before.onSave()
        runCurrent()
        val (sent, _) = source.added.single()

        val stillNew = entryForm(closeApp())
        assertNull(stillNew.state.value.redirectTo)
        assertEquals("50", stillNew.state.value.amount)

        source.goals = listOf(japan.copy(entries = listOf(sent)))
        assertEquals(
            SavingsEntryFormScreenViewModelContract.RedirectTo.Saved,
            entryForm(closeApp()).state.value.redirectTo,
        )
        // A correction typed after the answer was lost still has to be sent, all of it.
        before.onAmountChanged("60")
        runCurrent()
        val corrected = entryForm(closeApp())
        assertNull(corrected.state.value.redirectTo)
        assertEquals("60", corrected.state.value.amount)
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
                addSavingsEntryUseCase = AddSavingsEntryUseCase(source),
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
