package com.eyther.lumbridge.features.savings.presentation

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.savings.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.savings.data.fixtures.SavingsFixture
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.StopSavingsScheduleUseCase
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsGoalScreenViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.savings.testutil.TestHousehold
import com.eyther.lumbridge.features.savings.testutil.withViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsGoalScreenViewModelTest {
    private val savings = SavingsFixture(goals = listOf(JAPAN))

    @Test
    fun onlyADeletedGoalClosesItsPage() = runTest {
        withGoal { viewModel ->
            viewModel.onDeleteEntry(entry = JAPAN.entries.single())
            viewModel.onConfirmDelete()
            runCurrent()
            assertNull(viewModel.state.value.deleting)
            assertNull(viewModel.state.value.redirectTo)

            viewModel.onDeleteGoal()
            viewModel.onConfirmDelete()
            runCurrent()
            assertEquals(RedirectTo.Deleted, viewModel.state.value.redirectTo)
        }
    }

    @Test
    fun anOpenEntryClosesOnceItIsDeleted() = runTest {
        withGoal { viewModel ->
            val entry = JAPAN.entries.single()
            viewModel.onOpenEntry(entry = entry)
            runCurrent()
            assertEquals(entry, viewModel.state.value.openEntry)

            viewModel.onDeleteEntry(entry = entry)
            viewModel.onConfirmDelete()
            runCurrent()
            assertNull(viewModel.state.value.openEntry)
        }
    }

    private suspend fun TestScope.withGoal(
        block: suspend TestScope.(viewModel: SavingsGoalScreenViewModel) -> Unit,
    ) = withViewModel(
        create = {
            SavingsGoalScreenViewModel(
                params = SavingsGoalScreenViewModelContract.Params(goalId = JAPAN.id),
                getSavingsGoalsStreamUseCase = GetSavingsGoalsStreamUseCase(savings),
                getMembersStreamUseCase = GetMembersStreamUseCase(MembersFixture(listOf("you"))),
                deleteSavingsGoalUseCase = DeleteSavingsGoalUseCase(savings),
                deleteSavingsEntryUseCase = DeleteSavingsEntryUseCase(savings),
                stopSavingsScheduleUseCase = StopSavingsScheduleUseCase(savings),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )

    private companion object {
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
