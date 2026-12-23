package com.eyther.lumbridge.app.navigation.sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.DinnerSheets
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.dinner.presentation.components.bottomsheet.PlanDinnerBottomSheet
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract

@Composable
internal fun DinnerSheetHost(
    viewModel: DinnerScreenViewModelContract,
    content: @Composable () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val controller = rememberBottomSheetController()
    val shown = rememberLastOpen(value = state.plan)
    LaunchedEffect(state.plan == null) {
        if (state.plan == null) controller.hideBottomSheet()
        else controller.showBottomSheet(DinnerSheets.Plan)
    }
    controller.registerBottomSheet<DinnerSheets.Plan> {
        shown?.let { plan ->
            PlanDinnerBottomSheet(
                plan = plan,
                book = state.book,
                people = state.people,
                userId = state.userId,
                today = state.today,
                busy = state.busy,
                error = state.planError,
                onPlan = viewModel::onPlanChanged,
                onSave = viewModel::onSavePlan,
                onClose = viewModel::onClosePlan,
                onDismissError = viewModel::onDismissError,
            )
        }
    }
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !state.busy,
        onDismissed = viewModel::onClosePlan,
        content = content,
    )
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_delete_meal",
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
            error = state.deleteError,
        )
    }
}
