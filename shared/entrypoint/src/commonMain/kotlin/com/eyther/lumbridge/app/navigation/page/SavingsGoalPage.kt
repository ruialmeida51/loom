package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterSavingsGoalBottomSheets
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.app.navigation.model.sheet.SavingsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.savings.presentation.screen.SavingsGoalScreen
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_take_out
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** One goal and the sheet that shows a time money went in or out of it. */
@Composable
internal fun SavingsGoalPage(
    goalId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onMoney: (takingOut: Boolean) -> Unit,
    onDeleted: () -> Unit,
) {
    val viewModel: SavingsGoalScreenViewModelContract = koinViewModel {
        parametersOf(SavingsGoalScreenViewModelContract.Params(goalId = goalId))
    }
    val state by viewModel.state.platformCollectAsStateOnStart()
    val controller = rememberBottomSheetController()
    RegisterSavingsGoalBottomSheets(controller = controller, viewModel = viewModel)
    HandleBottomSheet(
        controller = controller,
        sheet = if (state.openEntry == null) null else SavingsSheets.Entry,
    )
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !state.busy,
        onDismissed = viewModel::onCloseEntry,
    ) {
        FlowScaffold(
            title = state.goal?.name.orEmpty(),
            onBack = onBack,
            backEnabled = !state.busy,
            actions = {
                state.goal?.let { goal ->
                    RecordMenu(
                        enabled = !state.busy,
                        onEdit = onEdit,
                        others = listOf(
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.toolbar_take_out),
                                enabled = !state.busy && goal.savedMinor > 0,
                                onClick = { onMoney(true) },
                            ),
                        ),
                        onDelete = viewModel::onDeleteGoal,
                    )
                }
            },
        ) {
            SavingsGoalScreen(
                viewModel = viewModel,
                onAddMoney = { onMoney(false) },
                onDeleted = onDeleted,
            )
        }
    }
    BusyNavigationGuard(busy = state.busy)
}
