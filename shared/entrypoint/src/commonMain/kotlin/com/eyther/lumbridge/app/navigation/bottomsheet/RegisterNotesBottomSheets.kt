package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.app.navigation.model.sheet.NotesSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.notes.presentation.components.bottomsheet.HouseNoteFormBottomSheet
import com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts.NotesScreenViewModelContract

/** A note being written or changed. */
@Composable
internal fun RegisterNotesBottomSheets(
    controller: BottomSheetController,
    viewModel: NotesScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val shown = rememberLastOpen(value = state.form)
    controller.registerBottomSheet<NotesSheets.Form> {
        shown?.let { note ->
            HouseNoteFormBottomSheet(
                note = note,
                busy = state.busy,
                canSave = state.canSave,
                error = state.formError,
                notice = state.formNotice,
                onKind = viewModel::onKindChanged,
                onTitle = viewModel::onTitleChanged,
                onBody = viewModel::onBodyChanged,
                onValue = viewModel::onValueChanged,
                onSave = viewModel::onSaveNote,
                menu = if (note.isNew) {
                    null
                } else {
                    {
                        RecordMenu(
                            enabled = !state.busy,
                            onEdit = null,
                            onDelete = { viewModel.onDeleteNote(note = note) },
                        )
                    }
                },
                onClose = viewModel::onCloseForm,
                onDismissError = viewModel::onDismissError,
            )
        }
    }
}
