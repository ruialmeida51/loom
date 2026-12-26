package com.eyther.lumbridge.features.dinner.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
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
import com.eyther.lumbridge.features.dinner.domain.usecase.DeleteMealUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetKitchenChoicesStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetIngredientAtHomeUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetMealServingsUseCase
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.MealScreenViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.dinner.testutil.TestHousehold
import com.eyther.lumbridge.features.dinner.testutil.withViewModel
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.AddShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingSelectionStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class MealScreenViewModelTest {
    private val dinner = DinnerFixture(meals = listOf(CURRY, OUR_BRAS))
    private val shopping = ShoppingFixture()
    private val choices = CommonKitchenChoicesDataSource(context = TestHousehold)

    @Test
    fun ingredientsJoinTheOpenListOnceEvenBeforeItLoadsAgain() = runTest {
        withMeal(meal = CURRY) { viewModel ->
            viewModel.onAddToList(ingredients = viewModel.state.value.needed)
            runCurrent()

            val item = shopping.added.single().single()
            assertEquals("market", item.listId)
            assertTrue(viewModel.state.value.needed.isEmpty())

            val before = shopping.snapshot.value.value
            shopping.snapshot.value = AppResult.Success(
                before.copy(lists = before.lists.map { it.copy(version = 2) }),
            )
            runCurrent()
            assertTrue(viewModel.state.value.needed.isEmpty(), "This load is too old to have it")

            shopping.snapshot.value = AppResult.Success(
                before.copy(items = listOf(item.copy(checked = true))),
            )
            runCurrent()
            assertFalse(viewModel.state.value.needed.isEmpty(), "Bought, so it can go on again")
        }
    }

    @Test
    fun tryingAgainAfterALostAnswerAddsTheSameItems() = runTest {
        withMeal(meal = CURRY) { viewModel ->
            shopping.offline = true
            viewModel.onAddToList(ingredients = viewModel.state.value.needed)
            runCurrent()
            assertFalse(viewModel.state.value.needed.isEmpty())
            viewModel.onAddToList(ingredients = viewModel.state.value.needed)
            runCurrent()

            assertEquals(2, shopping.added.size)
            assertEquals(shopping.added.first(), shopping.added.last())
        }
    }

    @Test
    fun whatIsAlreadyAtHomeIsNotBought() = runTest {
        withMeal(meal = CURRY) { viewModel ->
            val chickpeas = viewModel.state.value.ingredients.single().ingredient
            viewModel.onIngredientToggled(ingredient = chickpeas, atHome = true)
            runCurrent()
            assertTrue(viewModel.state.value.needed.isEmpty())

            viewModel.onIngredientToggled(ingredient = chickpeas, atHome = false)
            runCurrent()
            assertFalse(viewModel.state.value.needed.isEmpty())
        }
    }

    @Test
    fun howManyItIsForIsRememberedWhenThePageOpensAgain() = runTest {
        withMeal(meal = CURRY) { viewModel ->
            assertEquals(2, viewModel.state.value.servings)
            viewModel.onServingsChanged(servings = 6)
        }
        withMeal(meal = CURRY) { viewModel ->
            assertEquals(6, viewModel.state.value.servings)
        }
    }

    @Test
    fun deletingAnOwnMealClosesItsPage() = runTest {
        withMeal(meal = CURRY) { viewModel ->
            viewModel.onDeleteMeal()
            viewModel.onConfirmDelete()
            runCurrent()

            assertEquals(RedirectTo.Deleted, viewModel.state.value.redirectTo)
            assertNull(viewModel.state.value.feedback)
        }
    }

    @Test
    fun deletingTheHomesVersionOfAStarterMealStaysOnThePage() = runTest {
        withMeal(meal = OUR_BRAS) { viewModel ->
            viewModel.onDeleteMeal()
            viewModel.onConfirmDelete()
            runCurrent()

            assertNull(viewModel.state.value.redirectTo)
            assertNull(viewModel.state.value.deleteConfirmation)
        }
    }

    private suspend fun TestScope.withMeal(
        meal: MealDomain,
        block: suspend TestScope.(viewModel: MealScreenViewModel) -> Unit,
    ) = withViewModel(
        create = {
            MealScreenViewModel(
                params = MealScreenViewModelContract.Params(mealKey = meal.key),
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
                setMealServingsUseCase = SetMealServingsUseCase(choices),
                addIngredientsToListUseCase = AddIngredientsToListUseCase(
                    AddShoppingItemsUseCase(shopping),
                ),
                deleteMealUseCase = DeleteMealUseCase(dinner),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )

    private companion object {
        val CURRY = MealDomain(
            id = "curry",
            name = "Curry",
            ingredients = listOf(IngredientDomain(name = "Chickpeas", amount = "2 tins")),
            version = 1,
        )
        val OUR_BRAS = MealDomain(
            id = "ours",
            starterKey = "bacalhau_bras",
            name = "Our bacalhau",
            version = 1,
        )
    }
}
