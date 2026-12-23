package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.SavingsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.savings.presentation.components.bottomsheet.TargetMonthBottomSheet
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalFormScreenViewModelContract

/** When a goal should be reached. */
@Composable
internal fun RegisterSavingsGoalFormBottomSheets(
    controller: BottomSheetController,
    viewModel: SavingsGoalFormScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<SavingsSheets.Month> {
        TargetMonthBottomSheet(
            month = state.targetMonth,
            today = state.today,
            onSelected = { month ->
                viewModel.onMonthChanged(month)
                controller.hideBottomSheet()
            },
            onClose = controller::hideBottomSheet,
        )
    }
}
