package com.eyther.lumbridge.app.navigation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.EditAndDelete
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.model.DinnerDestination
import com.eyther.lumbridge.app.navigation.sheet.DinnerSheetHost
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.observeCurrentRoute
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.dinner.presentation.screen.DinnerScreen
import com.eyther.lumbridge.features.dinner.presentation.screen.MealFormScreen
import com.eyther.lumbridge.features.dinner.presentation.screen.MealScreen
import com.eyther.lumbridge.features.dinner.presentation.screen.MealsScreen
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealFormScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_all_meals
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_dinner
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_edit_meal
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_new_meal
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Tonight, the week and every meal, over one shared state. */
@Composable
internal fun DinnerHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = DinnerDestination.Overview) {
        subclass(DinnerDestination.Overview::class)
        subclass(DinnerDestination.Meals::class)
        subclass(DinnerDestination.Meal::class)
        subclass(DinnerDestination.MealForm::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: DinnerScreenViewModelContract = koinViewModel()
    val dinner by viewModel.state.platformCollectAsStateOnStart()
    val addMeal: @Composable RowScope.() -> Unit = {
        HeadingAction(
            modifier = Modifier.testTag("add_meal"),
            glyph = Glyph.PLUS,
            label = stringResource(Res.string.toolbar_new_meal),
            onClick = { navigator.navigateTo(DinnerDestination.MealForm(mealKey = null)) },
        )
    }
    // A failure belongs to the page it happened on.
    navigator.observeCurrentRoute { viewModel.onDismissError() }
    DinnerSheetHost(viewModel = viewModel) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                DinnerDestination.Overview ->
                    FlowScaffold(
                        title = stringResource(Res.string.toolbar_dinner),
                        onBack = onBack,
                        actions = addMeal,
                    ) {
                        DinnerScreen(
                            viewModel = viewModel,
                            onMeal = { navigator.navigateTo(DinnerDestination.Meal(it)) },
                            onMeals = { navigator.navigateTo(DinnerDestination.Meals) },
                        )
                    }
                DinnerDestination.Meals ->
                    FlowScaffold(
                        title = stringResource(Res.string.toolbar_all_meals),
                        onBack = navigator::goBack,
                        actions = addMeal,
                    ) {
                        MealsScreen(
                            viewModel = viewModel,
                            onMeal = { navigator.navigateTo(DinnerDestination.Meal(it)) },
                        )
                    }
                is DinnerDestination.Meal -> {
                    val meal = dinner.book.meal(key = key.mealKey)
                    FlowScaffold(
                        title = meal?.name.orEmpty(),
                        onBack = navigator::goBack,
                        actions = {
                            if (meal != null)
                                EditAndDelete(
                                    enabled = !dinner.busy,
                                    onEdit = {
                                        navigator.navigateTo(
                                            DinnerDestination.MealForm(mealKey = meal.key),
                                        )
                                    },
                                    // A starting meal is part of Loom until the home changes it.
                                    canDelete = !meal.isNew,
                                    onDelete = { viewModel.onDeleteMeal(meal = meal) },
                                )
                        },
                    ) {
                        LaunchedEffect(dinner.deletedKey) {
                            if (dinner.deletedKey == key.mealKey) navigator.goBack()
                        }
                        MealScreen(viewModel = viewModel, mealKey = key.mealKey)
                    }
                }
                is DinnerDestination.MealForm ->
                    MealFormHost(
                        mealKey = key.mealKey,
                        onBack = navigator::goBack,
                        onSaved = {
                            viewModel.onMealSaved()
                            navigator.goBack()
                        },
                    )
            }
        }
    }
}

@Composable
private fun MealFormHost(mealKey: String?, onBack: () -> Unit, onSaved: () -> Unit) {
    val viewModel: MealFormScreenViewModelContract = koinViewModel {
        parametersOf(MealFormScreenViewModelContract.Params(mealKey = mealKey))
    }
    val state by viewModel.state.platformCollectAsStateOnStart()
    FlowScaffold(
        title = stringResource(
            if (mealKey == null) Res.string.toolbar_new_meal else Res.string.toolbar_edit_meal,
        ),
        onBack = onBack,
        backEnabled = !state.busy,
    ) {
        MealFormScreen(viewModel = viewModel, onSaved = onSaved)
    }
    BusyNavigationGuard(busy = state.busy)
}
