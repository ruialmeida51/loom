package com.eyther.lumbridge.features.dinner.presentation

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.dinner.data.fixtures.DinnerFixture
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanDinnersUseCase
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.DinnerHostViewModel
import com.eyther.lumbridge.features.dinner.testutil.TestHousehold
import com.eyther.lumbridge.features.dinner.testutil.withViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DinnerHostViewModelTest {
    private val dinner = DinnerFixture(meals = listOf(CURRY))

    @Test
    fun aPlannedDayOpensWithWhatItHasAndReplacesIt() = runTest {
        withHost { viewModel ->
            viewModel.onPlanDay(day = FRIDAY, book = BOOK, people = persistentListOf())
            runCurrent()
            val plan = assertNotNull(viewModel.state.value.plan)
            assertEquals("alex", plan.cookId)
            assertEquals(CURRY.key, plan.mealKey)

            viewModel.onPlanChanged(plan = plan.copy(cookId = "you"))
            viewModel.onSavePlan()
            runCurrent()

            val (days, onlyIfEmpty) = dinner.plans.single()
            assertEquals("you", days.single().cookId)
            assertEquals(false, onlyIfEmpty)
            assertNull(viewModel.state.value.plan)
            assertNotNull(viewModel.state.value.feedback)
        }
    }

    private suspend fun TestScope.withHost(
        block: suspend TestScope.(viewModel: DinnerHostViewModel) -> Unit,
    ) = withViewModel(
        create = {
            DinnerHostViewModel(
                planDinnersUseCase = PlanDinnersUseCase(dinner),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )

    private companion object {
        val FRIDAY = LocalDate(2026, 12, 25)
        val CURRY = MealDomain(id = "curry", name = "Curry", version = 1)
        val BOOK = DinnerBookDomain(
            meals = listOf(CURRY),
            days = listOf(
                DinnerDayDomain(
                    day = FRIDAY,
                    kind = DinnerKindDomain.MEAL,
                    mealId = "curry",
                    title = "Curry",
                    cookId = "alex",
                ),
            ),
        )
    }
}
