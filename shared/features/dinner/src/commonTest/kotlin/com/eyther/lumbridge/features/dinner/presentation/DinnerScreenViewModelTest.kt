package com.eyther.lumbridge.features.dinner.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.dinner.data.fixtures.DinnerFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.ShoppingFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.ShoppingSelectionFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.StarterMealsFixture
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.AddIngredientsToListUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.DeleteMealUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanDinnersUseCase
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.DinnerScreenViewModel
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.AddShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingSelectionStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

@OptIn(ExperimentalCoroutinesApi::class)
class DinnerScreenViewModelTest {
    private val dinner = DinnerFixture(
        meals = listOf(
            MealDomain(
                id = "curry",
                name = "Curry",
                ingredients = listOf(IngredientDomain(name = "Chickpeas", amount = "2 tins")),
                version = 1,
            ),
        ),
    )
    private val shopping = ShoppingFixture()

    @Test
    fun ingredientsJoinTheOpenListOnceEvenBeforeItLoadsAgain() = runTest {
        withViewModel { viewModel ->
            val meal = viewModel.state.value.book.meals.single()
            viewModel.onAddToList(ingredients = viewModel.state.value.needs(meal = meal))
            runCurrent()

            assertEquals("market", shopping.added.single().single().listId)
            assertTrue(viewModel.state.value.needs(meal = meal).isEmpty())
        }
    }

    @Test
    fun tryingAgainAfterALostAnswerAddsTheSameItems() = runTest {
        withViewModel { viewModel ->
            val meal = viewModel.state.value.book.meals.single()
            shopping.offline = true
            viewModel.onAddToList(ingredients = viewModel.state.value.needs(meal = meal))
            runCurrent()
            assertFalse(viewModel.state.value.needs(meal = meal).isEmpty())
            viewModel.onAddToList(ingredients = viewModel.state.value.needs(meal = meal))
            runCurrent()

            assertEquals(2, shopping.added.size)
            assertEquals(shopping.added.first(), shopping.added.last())
        }
    }

    @Test
    fun fillingTheWeekLeavesDaysOthersPlannedAlone() = runTest {
        withViewModel { viewModel ->
            viewModel.onFillWeek()
            runCurrent()

            val (days, onlyIfEmpty) = dinner.plans.single()
            assertTrue(onlyIfEmpty)
            assertTrue(days.isNotEmpty())
        }
    }

    private suspend fun TestScope.withViewModel(
        block: suspend TestScope.(DinnerScreenViewModel) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val viewModel = DinnerScreenViewModel(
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
            planDinnersUseCase = PlanDinnersUseCase(dinner),
            deleteMealUseCase = DeleteMealUseCase(dinner),
            addIngredientsToListUseCase = AddIngredientsToListUseCase(
                AddShoppingItemsUseCase(shopping),
            ),
            context = context,
            logManager = LogManager(),
        )
        store.put("dinner", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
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
    }
}
