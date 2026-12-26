package com.eyther.lumbridge.features.dinner.presentation

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.data.fixtures.DinnerFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.ShoppingFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.ShoppingSelectionFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.StarterMealsFixture
import com.eyther.lumbridge.features.dinner.data.local.datasource.CommonKitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.AddIngredientsToListUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetKitchenChoicesStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanEmptyDaysUseCase
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_already_planned
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_planned
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPeriodUi
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.DinnerScreenViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.dinner.testutil.TestHousehold
import com.eyther.lumbridge.features.dinner.testutil.withViewModel
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.AddShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingSelectionStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

@OptIn(ExperimentalCoroutinesApi::class)
class DinnerScreenViewModelTest {
    private val dinner = DinnerFixture(
        meals = listOf(
            MealDomain(
                id = "curry",
                name = "Curry",
                serves = 2,
                ingredients = listOf(IngredientDomain(name = "Rice", amount = "200 g")),
                version = 1,
            ),
        ),
    )
    private val shopping = ShoppingFixture()
    private val choices = CommonKitchenChoicesDataSource(context = TestHousehold)

    @Test
    fun fillingTheEmptyDaysLeavesDaysOthersPlannedAlone() = runTest {
        withDinner { viewModel ->
            viewModel.onFillDays()
            runCurrent()

            val (days, onlyIfEmpty) = dinner.plans.single()
            assertTrue(onlyIfEmpty)
            assertEquals(1, days.count { it.day == viewModel.state.value.today })
        }
    }

    @Test
    fun aDinnerSomebodyElsePlannedFirstIsNotCalledPlanned() = runTest {
        withDinner { viewModel ->
            dinner.plannedByOthers = listOf(
                DinnerDayDomain(
                    day = viewModel.state.value.today,
                    kind = DinnerKindDomain.LEFTOVERS,
                    title = "Soup",
                    cookId = "alex",
                ),
            )
            viewModel.onCookTonight()
            runCurrent()

            assertEquals(
                TextResource.Resource(Res.string.dinner_already_planned),
                viewModel.state.value.feedback,
            )
        }
    }

    @Test
    fun aDinnerPlannedForTonightIsCalledPlanned() = runTest {
        withDinner { viewModel ->
            viewModel.onCookTonight()
            runCurrent()

            assertEquals(
                TextResource.Resource(Res.string.dinner_planned),
                viewModel.state.value.feedback,
            )
        }
    }

    @Test
    fun theNextDaysAreTheSixAfterTonight() = runTest {
        withDinner { viewModel ->
            val state = viewModel.state.value

            assertEquals((1..6).map { state.today.plus(it, DateTimeUnit.DAY) }, state.days)
            assertEquals(listOf(state.today) + state.days, state.emptyDays)
        }
    }

    @Test
    fun tonightAndTheNextDaysNeedTheirThingsTogether() = runTest {
        withDinner { viewModel ->
            val today = viewModel.state.value.today
            choices.setServings(mealKey = "curry", servings = 6)
            runCurrent()
            assertTrue(viewModel.state.value.needs.isEmpty())

            viewModel.onCookTonight()
            runCurrent()
            assertEquals("600 g", viewModel.state.value.needs.single().amount)

            dinner.plan(
                days = listOf(curryOn(today.plus(6, DateTimeUnit.DAY))),
                onlyIfEmpty = true,
            )
            runCurrent()
            assertEquals("600 g + 600 g", viewModel.state.value.needs.single().amount)

            dinner.plan(
                days = listOf(curryOn(today.plus(7, DateTimeUnit.DAY))),
                onlyIfEmpty = true,
            )
            runCurrent()
            assertEquals("600 g + 600 g", viewModel.state.value.needs.single().amount)
        }
    }

    @Test
    fun earlierDinnersGoBackAWeekAtATimeAndPlanNothing() = runTest {
        withDinner(period = DinnerPeriodUi.EARLIER) { viewModel ->
            val today = viewModel.state.value.today
            assertEquals(today.minus(1, DateTimeUnit.DAY), viewModel.state.value.days.last())
            assertFalse(viewModel.state.value.canGoAhead)

            viewModel.onWeekMoved(weeks = 1)
            viewModel.onWeekMoved(weeks = -1)
            runCurrent()

            assertEquals(today.minus(8, DateTimeUnit.DAY), viewModel.state.value.days.last())
            assertEquals(7, viewModel.state.value.days.size)
            assertTrue(viewModel.state.value.canGoAhead)
            viewModel.onFillDays()
            runCurrent()
            assertTrue(dinner.plans.isEmpty())
        }
    }

    @Test
    fun laterDinnersStartWhereTheNextDaysEndAndCanBeFilled() = runTest {
        withDinner(period = DinnerPeriodUi.LATER) { viewModel ->
            val today = viewModel.state.value.today
            assertEquals(today.plus(7, DateTimeUnit.DAY), viewModel.state.value.days.first())
            assertFalse(viewModel.state.value.canGoBack)

            viewModel.onWeekMoved(weeks = 1)
            viewModel.onFillDays()
            runCurrent()

            val (days) = dinner.plans.single()
            assertEquals(today.plus(14, DateTimeUnit.DAY), days.first().day)
            assertTrue(viewModel.state.value.canGoBack)
        }
    }

    private fun curryOn(day: LocalDate): DinnerDayDomain =
        DinnerDayDomain(
            day = day,
            kind = DinnerKindDomain.MEAL,
            mealId = "curry",
            title = "Curry",
            cookId = "alex",
        )

    private suspend fun TestScope.withDinner(
        period: DinnerPeriodUi = DinnerPeriodUi.NEXT,
        block: suspend TestScope.(viewModel: DinnerScreenViewModel) -> Unit,
    ) = withViewModel(
        create = {
            DinnerScreenViewModel(
                params = DinnerScreenViewModelContract.Params(period = period),
                getDinnerBookStreamUseCase = GetDinnerBookStreamUseCase(
                    dinnerDataSource = dinner,
                    starterMealsDataSource = StarterMealsFixture(),
                ),
                getMembersStreamUseCase = GetMembersStreamUseCase(
                    MembersFixture(names = listOf("you", "alex")),
                ),
                getShoppingStreamUseCase = GetShoppingStreamUseCase(shopping),
                getShoppingSelectionStreamUseCase = GetShoppingSelectionStreamUseCase(
                    ShoppingSelectionFixture(listId = "market"),
                ),
                getKitchenChoicesStreamUseCase = GetKitchenChoicesStreamUseCase(choices),
                addIngredientsToListUseCase = AddIngredientsToListUseCase(
                    AddShoppingItemsUseCase(shopping),
                ),
                planEmptyDaysUseCase = PlanEmptyDaysUseCase(dinner),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )
}
