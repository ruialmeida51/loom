package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.SavingsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet.ExpenseDateBottomSheet
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract

/** The day money was put aside or taken out. */
@Composable
internal fun RegisterSavingsEntryFormBottomSheets(
    controller: BottomSheetController,
    viewModel: SavingsEntryFormScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<SavingsSheets.Date> {
        ExpenseDateBottomSheet(
            date = state.happenedOn,
            onSelected = { date ->
                viewModel.onDateChanged(date)
                controller.hideBottomSheet()
            },
            onClose = controller::hideBottomSheet,
        )
    }
}
