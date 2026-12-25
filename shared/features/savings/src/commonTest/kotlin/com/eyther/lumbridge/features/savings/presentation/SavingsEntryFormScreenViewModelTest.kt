package com.eyther.lumbridge.features.savings.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.savings.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.savings.data.fixtures.SavingsFixture
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.usecase.AddSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsEntryFormScreenViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsEntryFormScreenViewModelTest {
    @Test
    fun tryingAgainWithoutMonthlyIsTheSameEntryAndSaysSo() = runTest {
        withViewModel { source, viewModel ->
            source.result = AppResult.Failure(CommonError.NoConnection())
            viewModel.onAmountChanged(value = "50")
            viewModel.onMonthlyChanged(value = true)
            runCurrent()
            viewModel.onSave()
            runCurrent()
            assertNotNull(viewModel.state.value.error)

            source.result = AppResult.Success(Unit)
            viewModel.onMonthlyChanged(value = false)
            runCurrent()
            viewModel.onSave()
            runCurrent()

            assertEquals(listOf(true, false), source.added.map { (_, monthly) -> monthly })
            assertEquals(1, source.added.map { (entry, _) -> entry.id }.distinct().size)
            assertNotNull(viewModel.state.value.redirectTo)
        }
    }

    @Test
    fun nobodyPromisesSomebodyElsesMoneyEveryMonth() = runTest {
        withViewModel { source, viewModel ->
            viewModel.onAmountChanged(value = "50")
            viewModel.onMonthlyChanged(value = true)
            viewModel.onMemberChanged(value = "alex")
            runCurrent()
            viewModel.onSave()
            runCurrent()

            val (entry, monthly) = source.added.single()
            assertEquals("alex", entry.memberId)
            assertEquals(false, monthly)
        }
    }

    @Test
    fun moneyFromTomorrowIsNotSavedYet() = runTest {
        withViewModel { source, viewModel ->
            viewModel.onAmountChanged(value = "50")
            viewModel.onDateChanged(value = today(context.timeZone).plus(1, DateTimeUnit.DAY))
            runCurrent()
            viewModel.onSave()
            runCurrent()
            assertTrue(source.added.isEmpty())
            assertNotNull(viewModel.state.value.error)

            viewModel.onDateChanged(value = today(context.timeZone))
            runCurrent()
            viewModel.onSave()
            runCurrent()
            assertEquals(1, source.added.size)
        }
    }

    private suspend fun TestScope.withViewModel(
        block: suspend TestScope.(
            source: SavingsFixture,
            viewModel: SavingsEntryFormScreenViewModel,
        ) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = SavingsFixture(goals = listOf(SavingsGoalDomain(id = "japan", name = "Japan")))
        val members = MembersFixture(names = listOf("you", "alex"))
        val store = ViewModelStore()
        val viewModel = SavingsEntryFormScreenViewModel(
            params = SavingsEntryFormScreenViewModelContract.Params(
                goalId = "japan",
                takingOut = false,
            ),
            getSavingsGoalsStreamUseCase = GetSavingsGoalsStreamUseCase(source),
            getMembersStreamUseCase = GetMembersStreamUseCase(members),
            addSavingsEntryUseCase = AddSavingsEntryUseCase(source, context),
            context = context,
            logManager = LogManager(),
            savedStateHandle = SavedStateHandle(),
        )
        store.put("entry", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            advanceTimeBy(FIRST_LOAD)
            runCurrent()
            block(source, viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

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
