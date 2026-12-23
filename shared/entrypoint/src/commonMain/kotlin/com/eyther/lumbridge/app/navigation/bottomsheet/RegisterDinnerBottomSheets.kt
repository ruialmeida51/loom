package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.DinnerSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.dinner.presentation.components.bottomsheet.PlanDinnerBottomSheet
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerHostViewModelContract

/** What is for dinner on one day, planned from the week or from a meal. */
@Composable
internal fun RegisterDinnerBottomSheets(
    controller: BottomSheetController,
    viewModel: DinnerHostViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val shown = rememberLastOpen(value = state.plan)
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
                onDismissError = viewModel::onDismissPlanError,
            )
        }
    }
}
