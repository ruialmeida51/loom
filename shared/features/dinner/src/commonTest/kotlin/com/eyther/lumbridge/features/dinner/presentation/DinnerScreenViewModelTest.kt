package com.eyther.lumbridge.features.dinner.presentation

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.dinner.data.fixtures.DinnerFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.ShoppingFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.ShoppingSelectionFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.StarterMealsFixture
import com.eyther.lumbridge.features.dinner.data.local.datasource.CommonKitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.AddIngredientsToListUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetKitchenChoicesStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanDinnersUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetIngredientAtHomeUseCase
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.DinnerScreenViewModel
import com.eyther.lumbridge.features.dinner.testutil.TestHousehold
import com.eyther.lumbridge.features.dinner.testutil.withViewModel
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.AddShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingSelectionStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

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
    fun fillingTheWeekLeavesDaysOthersPlannedAlone() = runTest {
        withDinner { viewModel ->
            viewModel.onFillWeek()
            runCurrent()

            val (days, onlyIfEmpty) = dinner.plans.single()
            assertTrue(onlyIfEmpty)
            assertEquals(1, days.count { it.day == viewModel.state.value.today })
        }
    }

    @Test
    fun tonightIsForAsManyAsWereChosenOnTheMealsPage() = runTest {
        withDinner { viewModel ->
            choices.setServings(mealKey = "curry", servings = 6)
            runCurrent()

            assertEquals("600 g", viewModel.state.value.tonightNeeds.needed.single().amount)
        }
    }

    private suspend fun TestScope.withDinner(
        block: suspend TestScope.(viewModel: DinnerScreenViewModel) -> Unit,
    ) = withViewModel(
        create = {
            DinnerScreenViewModel(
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
                setIngredientAtHomeUseCase = SetIngredientAtHomeUseCase(choices),
                addIngredientsToListUseCase = AddIngredientsToListUseCase(
                    AddShoppingItemsUseCase(shopping),
                ),
                planDinnersUseCase = PlanDinnersUseCase(dinner),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )
}
