package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterSavingsEntryFormBottomSheets
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterSavingsGoalFormBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.EditAndDelete
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.HostFeedback
import com.eyther.lumbridge.app.navigation.model.SavingsDestination
import com.eyther.lumbridge.app.navigation.model.sheet.SavingsSheets
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsEntryFormScreen
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsGoalFormScreen
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsGoalScreen
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsScreen
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsHostViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_add_money
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_edit_goal
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_new_goal
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_savings
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_take_out
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The goals, one goal, and the two forms that change them. */
@Composable
internal fun SavingsHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = SavingsDestination.Goals) {
        subclass(SavingsDestination.Goals::class)
        subclass(SavingsDestination.Goal::class)
        subclass(SavingsDestination.GoalForm::class)
        subclass(SavingsDestination.EntryForm::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val hostViewModel: SavingsHostViewModelContract = koinViewModel()
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    HostFeedback(message = hostState.feedback, onDismiss = hostViewModel::onFeedbackDismissed) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                SavingsDestination.Goals -> {
                    val viewModel: SavingsScreenViewModelContract = koinViewModel()
                    FlowScaffold(
                        title = stringResource(Res.string.toolbar_savings),
                        onBack = onBack,
                        actions = {
                            HeadingAction(
                                modifier = Modifier.testTag("add_goal"),
                                glyph = Glyph.PLUS,
                                label = stringResource(Res.string.toolbar_new_goal),
                                onClick = {
                                    navigator.navigateTo(SavingsDestination.GoalForm(goalId = null))
                                },
                            )
                        },
                    ) {
                        SavingsScreen(
                            viewModel = viewModel,
                            onGoal = { navigator.navigateTo(SavingsDestination.Goal(goalId = it)) },
                            onAddMoney = { goalId ->
                                navigator.navigateTo(
                                    SavingsDestination.EntryForm(
                                        goalId = goalId,
                                        takingOut = false,
                                    ),
                                )
                            },
                        )
                    }
                }
                is SavingsDestination.Goal -> {
                    val viewModel: SavingsGoalScreenViewModelContract = koinViewModel {
                        parametersOf(SavingsGoalScreenViewModelContract.Params(goalId = key.goalId))
                    }
                    val goalState by viewModel.state.platformCollectAsStateOnStart()
                    FlowScaffold(
                        title = goalState.goal?.name.orEmpty(),
                        onBack = navigator::goBack,
                        backEnabled = !goalState.busy,
                        actions = {
                            if (goalState.goal != null)
                                EditAndDelete(
                                    enabled = !goalState.busy,
                                    onEdit = {
                                        navigator.navigateTo(
                                            SavingsDestination.GoalForm(goalId = key.goalId),
                                        )
                                    },
                                    onDelete = viewModel::onDeleteGoal,
                                )
                        },
                    ) {
                        SavingsGoalScreen(
                            viewModel = viewModel,
                            onAddMoney = {
                                navigator.navigateTo(
                                    SavingsDestination.EntryForm(
                                        goalId = key.goalId,
                                        takingOut = false,
                                    ),
                                )
                            },
                            onTakeOut = {
                                navigator.navigateTo(
                                    SavingsDestination.EntryForm(
                                        goalId = key.goalId,
                                        takingOut = true,
                                    ),
                                )
                            },
                            onDeleted = {
                                hostViewModel.onGoalDeleted()
                                navigator.goBack()
                            },
                        )
                    }
                    BusyNavigationGuard(busy = goalState.busy)
                }
                is SavingsDestination.GoalForm -> {
                    val viewModel: SavingsGoalFormScreenViewModelContract = koinViewModel {
                        parametersOf(
                            SavingsGoalFormScreenViewModelContract.Params(goalId = key.goalId),
                        )
                    }
                    val formState by viewModel.state.platformCollectAsStateOnStart()
                    val controller = rememberBottomSheetController()
                    RegisterSavingsGoalFormBottomSheets(
                        controller = controller,
                        viewModel = viewModel,
                    )
                    BottomSheetLayout(
                        controller = controller,
                        dismissEnabled = !formState.busy,
                        onDismissed = {},
                    ) {
                        FlowScaffold(
                            title = stringResource(
                                if (key.goalId == null) Res.string.toolbar_new_goal
                                else Res.string.toolbar_edit_goal,
                            ),
                            onBack = navigator::goBack,
                            backEnabled = !formState.busy,
                        ) {
                            SavingsGoalFormScreen(
                                viewModel = viewModel,
                                onSaved = {
                                    hostViewModel.onGoalSaved()
                                    navigator.goBack()
                                },
                                onMonth = { controller.showBottomSheet(SavingsSheets.Month) },
                            )
                        }
                    }
                    BusyNavigationGuard(busy = formState.busy)
                }
                is SavingsDestination.EntryForm -> {
                    val viewModel: SavingsEntryFormScreenViewModelContract = koinViewModel {
                        parametersOf(
                            SavingsEntryFormScreenViewModelContract.Params(
                                goalId = key.goalId,
                                takingOut = key.takingOut,
                            ),
                        )
                    }
                    val formState by viewModel.state.platformCollectAsStateOnStart()
                    val controller = rememberBottomSheetController()
                    RegisterSavingsEntryFormBottomSheets(
                        controller = controller,
                        viewModel = viewModel,
                    )
                    BottomSheetLayout(
                        controller = controller,
                        dismissEnabled = !formState.busy,
                        onDismissed = {},
                    ) {
                        FlowScaffold(
                            title = stringResource(
                                if (key.takingOut) Res.string.toolbar_take_out
                                else Res.string.toolbar_add_money,
                            ),
                            onBack = navigator::goBack,
                            backEnabled = !formState.busy,
                        ) {
                            SavingsEntryFormScreen(
                                viewModel = viewModel,
                                onSaved = {
                                    hostViewModel.onMoneySaved(takenOut = key.takingOut)
                                    navigator.goBack()
                                },
                                onDate = { controller.showBottomSheet(SavingsSheets.Date) },
                            )
                        }
                    }
                    BusyNavigationGuard(busy = formState.busy)
                }
            }
        }
    }
}
