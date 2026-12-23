package com.eyther.lumbridge.features.savings.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.savings.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.savings.data.fixtures.SavingsFixture
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.StopSavingsScheduleUseCase
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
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
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsScreenViewModelTest {
    @Test
    fun onlyADeletedGoalClosesItsPage() = runTest {
        withViewModel { viewModel ->
            viewModel.onDeleteEntry(entry = JAPAN.entries.single())
            viewModel.onConfirmDelete()
            runCurrent()
            assertNull(viewModel.state.value.deleting)
            assertNull(viewModel.state.value.deletedGoalId)

            viewModel.onDeleteGoal(goal = JAPAN)
            viewModel.onConfirmDelete()
            runCurrent()
            assertEquals("japan", viewModel.state.value.deletedGoalId)
        }
    }

    private suspend fun TestScope.withViewModel(
        block: suspend TestScope.(viewModel: SavingsScreenViewModel) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = SavingsFixture(goals = listOf(JAPAN))
        val store = ViewModelStore()
        val viewModel = SavingsScreenViewModel(
            getSavingsGoalsStreamUseCase = GetSavingsGoalsStreamUseCase(source),
            getMembersStreamUseCase = GetMembersStreamUseCase(MembersFixture(listOf("you"))),
            deleteSavingsGoalUseCase = DeleteSavingsGoalUseCase(source),
            deleteSavingsEntryUseCase = DeleteSavingsEntryUseCase(source),
            stopSavingsScheduleUseCase = StopSavingsScheduleUseCase(source),
            context = context,
            logManager = LogManager(),
        )
        store.put("savings", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            advanceTimeBy(FIRST_LOAD)
            runCurrent()
            block(viewModel)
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
        val JAPAN = SavingsGoalDomain(
            id = "japan",
            name = "Japan",
            entries = listOf(
                SavingsEntryDomain(
                    id = "first",
                    goalId = "japan",
                    memberId = "you",
                    amountMinor = 50_00,
                    note = "",
                    happenedOn = LocalDate(2026, 12, 1),
                ),
            ),
        )
    }
}
