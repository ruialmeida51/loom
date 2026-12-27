package com.eyther.lumbridge.features.dinner.presentation

import androidx.lifecycle.SavedStateHandle
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.dinner.data.fixtures.DinnerFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.dinner.data.fixtures.StarterMealsFixture
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SaveMealUseCase
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.MealFormScreenViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealFormScreenViewModelContract
import com.eyther.lumbridge.features.dinner.testutil.TestHousehold
import com.eyther.lumbridge.features.dinner.testutil.withViewModel
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** What a meal's form keeps when the system closes the app in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class MealDraftRestoreTest {
    private val phone = SavedStateHandle()
    private var sent: MealDomain? = null

    @Test
    fun aMealThatHadBeenSavedIsCorrected() = runTest {
        withForm(meals = emptyList(), savedStateHandle = phone) { viewModel ->
            viewModel.onNameChanged("Fish stew ")
            viewModel.onIngredientChanged(
                viewModel.state.value.ingredients.first().copy(name = "Hake", amount = "1 kg"),
            )
            runCurrent()
            viewModel.onSave()
            runCurrent()
        }
        val meal = assertNotNull(sent)

        withForm(meals = emptyList(), savedStateHandle = closeApp()) { viewModel ->
            assertNull(viewModel.state.value.redirectTo)
            assertEquals("Fish stew ", viewModel.state.value.name)
            assertEquals("Hake", viewModel.state.value.ingredients.first().name)
        }
        val arrived = meal.copy(name = "Stew", ingredients = emptyList(), version = 2)
        withForm(meals = listOf(arrived), savedStateHandle = closeApp()) { viewModel ->
            assertNull(viewModel.state.value.redirectTo)
            assertNotNull(viewModel.state.value.notice)
            viewModel.onSave()
            runCurrent()
            assertEquals(meal.id, sent?.id)
            assertEquals(2, sent?.version)
            assertEquals(meal.name, sent?.name)
            assertEquals(meal.ingredients, sent?.ingredients)
        }
    }

    @Test
    fun ingredientsAreSavedInTheOrderTheyWereDraggedTo() = runTest {
        withForm(meals = emptyList(), savedStateHandle = phone) { viewModel ->
            viewModel.onNameChanged("Fish stew")
            viewModel.onAddIngredient()
            runCurrent()
            val (first, second) = viewModel.state.value.ingredients
            viewModel.onIngredientChanged(first.copy(name = "Hake"))
            viewModel.onIngredientChanged(second.copy(name = "Potatoes"))
            runCurrent()
            viewModel.onIngredientsReordered(ids = listOf(second.id, first.id))
            runCurrent()
            viewModel.onSave()
            runCurrent()
        }
        assertEquals(listOf("Potatoes", "Hake"), sent?.ingredients?.map { it.name })
    }

    private suspend fun TestScope.withForm(
        meals: List<MealDomain>,
        savedStateHandle: SavedStateHandle,
        block: suspend TestScope.(viewModel: MealFormScreenViewModel) -> Unit,
    ) {
        val source = object : DinnerDataSource by DinnerFixture(meals = meals) {
            override suspend fun saveMeal(meal: MealDomain): AppResult<Unit> {
                sent = meal
                return AppResult.Failure(CommonError.NoConnection())
            }
        }
        withViewModel(
            create = {
                MealFormScreenViewModel(
                    params = MealFormScreenViewModelContract.Params(mealKey = null),
                    getDinnerBookStreamUseCase = GetDinnerBookStreamUseCase(
                        dinnerDataSource = source,
                        starterMealsDataSource = StarterMealsFixture(),
                    ),
                    getMembersStreamUseCase = GetMembersStreamUseCase(
                        MembersFixture(names = listOf("you", "alex")),
                    ),
                    saveMealUseCase = SaveMealUseCase(source),
                    context = TestHousehold,
                    logManager = LogManager(),
                    savedStateHandle = savedStateHandle,
                )
            },
            state = { it.state },
            block = block,
        )
    }

    private fun closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )
}
