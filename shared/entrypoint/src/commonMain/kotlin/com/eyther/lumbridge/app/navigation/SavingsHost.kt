package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.EditAndDelete
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.model.SavingsDestination
import com.eyther.lumbridge.app.navigation.model.sheet.SavingsSheets
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.observeCurrentRoute
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.ExpenseDateBottomSheet
import com.eyther.lumbridge.features.savings.presentation.components.bottomsheet.TargetMonthBottomSheet
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsEntryFormScreen
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsGoalFormScreen
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsGoalScreen
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsScreen
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalFormScreenViewModelContract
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
    val viewModel: SavingsScreenViewModelContract = koinViewModel()
    val savings by viewModel.state.platformCollectAsStateOnStart()
    // A failure belongs to the page it happened on.
    navigator.observeCurrentRoute { viewModel.onDismissScheduleError() }
    HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
        when (key) {
            SavingsDestination.Goals ->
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
                                SavingsDestination.EntryForm(goalId = goalId, takingOut = false),
                            )
                        },
                    )
                }
            is SavingsDestination.Goal -> {
                val goal = savings.goal(id = key.goalId)
                FlowScaffold(
                    title = goal?.name.orEmpty(),
                    onBack = navigator::goBack,
                    actions = {
                        if (goal != null)
                            EditAndDelete(
                                enabled = !savings.busy,
                                onEdit = {
                                    navigator.navigateTo(
                                        SavingsDestination.GoalForm(goalId = goal.id),
                                    )
                                },
                                onDelete = { viewModel.onDeleteGoal(goal = goal) },
                            )
                    },
                ) {
                    LaunchedEffect(savings.deletedGoalId) {
                        if (savings.deletedGoalId == key.goalId) navigator.goBack()
                    }
                    SavingsGoalScreen(
                        viewModel = viewModel,
                        goalId = key.goalId,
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
                    )
                }
            }
            is SavingsDestination.GoalForm ->
                SavingsGoalFormHost(
                    goalId = key.goalId,
                    onBack = navigator::goBack,
                    onSaved = {
                        viewModel.onGoalSaved()
                        navigator.goBack()
                    },
                )
            is SavingsDestination.EntryForm ->
                SavingsEntryFormHost(
                    goalId = key.goalId,
                    takingOut = key.takingOut,
                    onBack = navigator::goBack,
                    onSaved = {
                        viewModel.onMoneySaved(takenOut = key.takingOut)
                        navigator.goBack()
                    },
                )
        }
    }
    savings.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = savings.busy,
            confirmationTag = "confirm_delete_savings",
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
            error = savings.deleteError,
        )
    }
}

@Composable
private fun SavingsGoalFormHost(goalId: String?, onBack: () -> Unit, onSaved: () -> Unit) {
    val viewModel: SavingsGoalFormScreenViewModelContract = koinViewModel {
        parametersOf(SavingsGoalFormScreenViewModelContract.Params(goalId = goalId))
    }
    val state by viewModel.state.platformCollectAsStateOnStart()
    val sheets = rememberBottomSheetController()
    sheets.registerBottomSheet<SavingsSheets.Month> {
        TargetMonthBottomSheet(
            month = state.targetMonth,
            today = state.today,
            onSelected = { month ->
                viewModel.onMonthChanged(month)
                sheets.hideBottomSheet()
            },
            onClose = sheets::hideBottomSheet,
        )
    }
    BottomSheetLayout(controller = sheets, dismissEnabled = !state.busy, onDismissed = {}) {
        FlowScaffold(
            title = stringResource(
                if (goalId == null) Res.string.toolbar_new_goal else Res.string.toolbar_edit_goal,
            ),
            onBack = onBack,
            backEnabled = !state.busy,
        ) {
            SavingsGoalFormScreen(
                viewModel = viewModel,
                onSaved = onSaved,
                onMonth = { sheets.showBottomSheet(SavingsSheets.Month) },
            )
        }
    }
    BusyNavigationGuard(busy = state.busy)
}

@Composable
private fun SavingsEntryFormHost(
    goalId: String,
    takingOut: Boolean,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val viewModel: SavingsEntryFormScreenViewModelContract = koinViewModel {
        parametersOf(
            SavingsEntryFormScreenViewModelContract.Params(
                goalId = goalId,
                takingOut = takingOut,
            ),
        )
    }
    val state by viewModel.state.platformCollectAsStateOnStart()
    val sheets = rememberBottomSheetController()
    sheets.registerBottomSheet<SavingsSheets.Date> {
        ExpenseDateBottomSheet(
            date = state.happenedOn,
            onSelected = { date ->
                viewModel.onDateChanged(date)
                sheets.hideBottomSheet()
            },
            onClose = sheets::hideBottomSheet,
        )
    }
    BottomSheetLayout(controller = sheets, dismissEnabled = !state.busy, onDismissed = {}) {
        FlowScaffold(
            title = stringResource(
                if (takingOut) Res.string.toolbar_take_out else Res.string.toolbar_add_money,
            ),
            onBack = onBack,
            backEnabled = !state.busy,
        ) {
            SavingsEntryFormScreen(
                viewModel = viewModel,
                onSaved = onSaved,
                onDate = { sheets.showBottomSheet(SavingsSheets.Date) },
            )
        }
    }
    BusyNavigationGuard(busy = state.busy)
}
