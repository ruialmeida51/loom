package com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import kotlinx.coroutines.flow.StateFlow

abstract class NotesScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<NotesState>

    abstract fun onRefresh()

    abstract fun onAddNote()

    abstract fun onEditNote(note: HouseNoteDomain)

    abstract fun onKindChanged(kind: HouseNoteKindDomain)

    abstract fun onTitleChanged(value: String)

    abstract fun onBodyChanged(value: String)

    abstract fun onValueChanged(value: String)

    abstract fun onSaveNote()

    abstract fun onCloseForm()

    abstract fun onPasswordCopied()

    abstract fun onDeleteNote(note: HouseNoteDomain)

    abstract fun onConfirmDelete()

    abstract fun onDismissDelete()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
