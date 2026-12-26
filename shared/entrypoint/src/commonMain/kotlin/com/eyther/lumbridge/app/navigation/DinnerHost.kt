package com.eyther.lumbridge.app.navigation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterDinnerBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.EditAndDelete
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.HostFeedback
import com.eyther.lumbridge.app.navigation.model.DinnerDestination
import com.eyther.lumbridge.app.navigation.model.sheet.DinnerSheets
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPeriodUi
import com.eyther.lumbridge.features.dinner.presentation.screen.DinnerScreen
import com.eyther.lumbridge.features.dinner.presentation.screen.MealFormScreen
import com.eyther.lumbridge.features.dinner.presentation.screen.MealScreen
import com.eyther.lumbridge.features.dinner.presentation.screen.MealsScreen
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerHostViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealFormScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealsScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_all_meals
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_dinner
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_earlier_dinners
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_edit_meal
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_later_dinners
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_new_meal
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The dinner page, the dinners before and after it, every meal, one meal and its form. */
@Composable
internal fun DinnerHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = DinnerDestination.Overview) {
        subclass(DinnerDestination.Overview::class)
        subclass(DinnerDestination.Earlier::class)
        subclass(DinnerDestination.Later::class)
        subclass(DinnerDestination.Meals::class)
        subclass(DinnerDestination.Meal::class)
        subclass(DinnerDestination.MealForm::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val controller = rememberBottomSheetController()
    val hostViewModel: DinnerHostViewModelContract = koinViewModel()
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    val addMeal: @Composable RowScope.() -> Unit = {
        HeadingAction(
            modifier = Modifier.testTag("add_meal"),
            glyph = Glyph.PLUS,
            label = stringResource(Res.string.toolbar_new_meal),
            onClick = { navigator.navigateTo(DinnerDestination.MealForm(mealKey = null)) },
        )
    }
    RegisterDinnerBottomSheets(controller = controller, viewModel = hostViewModel)
    HandleBottomSheet(
        controller = controller,
        sheet = if (hostState.plan == null) null else DinnerSheets.Plan,
    )
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !hostState.busy,
        onDismissed = hostViewModel::onClosePlan,
    ) {
        HostFeedback(
            message = hostState.feedback,
            onDismiss = hostViewModel::onFeedbackDismissed,
        ) {
            HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
                when (key) {
                    DinnerDestination.Overview,
                    DinnerDestination.Earlier,
                    DinnerDestination.Later -> {
                        val isRoot = key == DinnerDestination.Overview
                        val viewModel = dinnerViewModel(
                            period = when (key) {
                                DinnerDestination.Earlier -> DinnerPeriodUi.EARLIER
                                DinnerDestination.Later -> DinnerPeriodUi.LATER
                                else -> DinnerPeriodUi.NEXT
                            },
                        )
                        val dinnerState by viewModel.state.platformCollectAsStateOnStart()
                        FlowScaffold(
                            title = stringResource(
                                when (key) {
                                    DinnerDestination.Earlier -> Res.string.toolbar_earlier_dinners
                                    DinnerDestination.Later -> Res.string.toolbar_later_dinners
                                    else -> Res.string.toolbar_dinner
                                },
                            ),
                            onBack = if (isRoot) onBack else navigator::goBack,
                            backEnabled = !dinnerState.busy,
                            actions = if (isRoot) addMeal else ({}),
                        ) {
                            DinnerScreen(
                                viewModel = viewModel,
                                onMeal = { navigator.navigateTo(DinnerDestination.Meal(it)) },
                                onMeals = { navigator.navigateTo(DinnerDestination.Meals) },
                                onEarlier = { navigator.navigateTo(DinnerDestination.Earlier) },
                                onLater = { navigator.navigateTo(DinnerDestination.Later) },
                                onPlanDay = { day ->
                                    hostViewModel.onPlanDay(
                                        day = day,
                                        book = dinnerState.book,
                                        people = dinnerState.people,
                                    )
                                },
                            )
                        }
                        BusyNavigationGuard(busy = dinnerState.busy)
                    }
                    DinnerDestination.Meals -> {
                        val viewModel: MealsScreenViewModelContract = koinViewModel()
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
                    }
                    is DinnerDestination.Meal -> {
                        val viewModel: MealScreenViewModelContract = koinViewModel {
                            parametersOf(MealScreenViewModelContract.Params(mealKey = key.mealKey))
                        }
                        val mealState by viewModel.state.platformCollectAsStateOnStart()
                        FlowScaffold(
                            title = mealState.meal?.name.orEmpty(),
                            onBack = navigator::goBack,
                            backEnabled = !mealState.busy,
                            actions = {
                                mealState.meal?.let { meal ->
                                    EditAndDelete(
                                        enabled = !mealState.busy,
                                        onEdit = {
                                            navigator.navigateTo(
                                                DinnerDestination.MealForm(mealKey = meal.key),
                                            )
                                        },
                                        // A starter meal is Loom's until the home changes it.
                                        canDelete = !meal.isNew,
                                        onDelete = viewModel::onDeleteMeal,
                                    )
                                }
                            },
                        ) {
                            MealScreen(
                                viewModel = viewModel,
                                onPlan = { meal ->
                                    hostViewModel.onPlanMeal(
                                        meal = meal,
                                        book = mealState.book,
                                        people = mealState.people,
                                    )
                                },
                                onDeleted = {
                                    hostViewModel.onMealDeleted()
                                    navigator.goBack()
                                },
                            )
                        }
                        BusyNavigationGuard(busy = mealState.busy)
                    }
                    is DinnerDestination.MealForm -> {
                        val viewModel: MealFormScreenViewModelContract = koinViewModel {
                            parametersOf(
                                MealFormScreenViewModelContract.Params(mealKey = key.mealKey),
                            )
                        }
                        val formState by viewModel.state.platformCollectAsStateOnStart()
                        FlowScaffold(
                            title = stringResource(
                                if (key.mealKey == null) Res.string.toolbar_new_meal
                                else Res.string.toolbar_edit_meal,
                            ),
                            onBack = navigator::goBack,
                            backEnabled = !formState.busy,
                        ) {
                            MealFormScreen(
                                viewModel = viewModel,
                                onSaved = {
                                    hostViewModel.onMealSaved()
                                    navigator.goBack()
                                },
                            )
                        }
                        BusyNavigationGuard(busy = formState.busy)
                    }
                }
            }
        }
    }
}

@Composable
private fun dinnerViewModel(period: DinnerPeriodUi): DinnerScreenViewModelContract =
    koinViewModel { parametersOf(DinnerScreenViewModelContract.Params(period = period)) }
