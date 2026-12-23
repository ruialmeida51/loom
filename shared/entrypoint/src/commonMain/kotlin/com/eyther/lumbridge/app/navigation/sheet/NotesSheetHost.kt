package com.eyther.lumbridge.app.navigation.sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.NotesSheets
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.notes.presentation.components.bottomsheet.HouseNoteFormBottomSheet
import com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts.NotesScreenViewModelContract

@Composable
internal fun NotesSheetHost(
    viewModel: NotesScreenViewModelContract,
    content: @Composable () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val controller = rememberBottomSheetController()
    val shown = rememberLastOpen(value = state.form)
    LaunchedEffect(state.form == null) {
        if (state.form == null) controller.hideBottomSheet()
        else controller.showBottomSheet(NotesSheets.Form)
    }
    controller.registerBottomSheet<NotesSheets.Form> {
        shown?.let { note ->
            HouseNoteFormBottomSheet(
                note = note,
                busy = state.busy,
                canSave = state.canSave,
                error = state.formError,
                onKind = viewModel::onKindChanged,
                onTitle = viewModel::onTitleChanged,
                onBody = viewModel::onBodyChanged,
                onValue = viewModel::onValueChanged,
                onSave = viewModel::onSaveNote,
                onDelete = { viewModel.onDeleteNote(note = note) },
                onClose = viewModel::onCloseForm,
                onDismissError = viewModel::onDismissError,
            )
        }
    }
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !state.busy,
        onDismissed = viewModel::onCloseForm,
        content = content,
    )
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_delete_note",
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
            error = state.deleteError,
        )
    }
}
