package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.app.navigation.model.sheet.SavingsSheets
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.savings.presentation.components.bottomsheet.SavingsEntryBottomSheet
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalScreenViewModelContract

/** One time money went in or out of a goal. */
@Composable
internal fun RegisterSavingsGoalBottomSheets(
    controller: BottomSheetController,
    viewModel: SavingsGoalScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val shown = rememberLastOpen(value = state.openEntry)
    controller.registerBottomSheet<SavingsSheets.Entry> {
        shown?.let { entry ->
            SavingsEntryBottomSheet(
                entry = entry,
                member = state.members.firstOrNull { it.id == entry.memberId },
                isYou = entry.memberId == state.userId,
                currency = state.currency,
                today = state.today,
                menu = {
                    RecordMenu(
                        enabled = !state.busy,
                        onEdit = null,
                        onDelete = { viewModel.onDeleteEntry(entry = entry) },
                    )
                },
                onClose = viewModel::onCloseEntry,
            )
        }
    }
}
