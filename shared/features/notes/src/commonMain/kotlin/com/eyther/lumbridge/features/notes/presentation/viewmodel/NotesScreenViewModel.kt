package com.eyther.lumbridge.features.notes.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.viewmodel.SavedDraft
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import com.eyther.lumbridge.features.notes.domain.usecase.DeleteHouseNoteUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseActivityStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseNotesStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.SaveHouseNoteUseCase
import com.eyther.lumbridge.features.notes.generated.resources.Res
import com.eyther.lumbridge.features.notes.generated.resources.notes_copied
import com.eyther.lumbridge.features.notes.generated.resources.notes_deleted
import com.eyther.lumbridge.features.notes.generated.resources.notes_password_not_kept
import com.eyther.lumbridge.features.notes.generated.resources.notes_saved
import com.eyther.lumbridge.features.notes.presentation.mapper.toNotesTextResource
import com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts.NotesScreenViewModelContract
import com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts.NotesState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.serialization.Serializable

private const val TAG = "NotesScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class NotesScreenViewModel(
    private val getHouseNotesStreamUseCase: GetHouseNotesStreamUseCase,
    private val getHouseActivityStreamUseCase: GetHouseActivityStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveHouseNoteUseCase: SaveHouseNoteUseCase,
    private val deleteHouseNoteUseCase: DeleteHouseNoteUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
    savedStateHandle: SavedStateHandle,
) : NotesScreenViewModelContract() {
    /**
     * @param valueIsPassword [value] was a Wi-Fi password, so it is left out.
     * @param passwordTyped It is not the password the home already has, so it is lost.
     */
    @Serializable
    private data class NoteDraft(
        val kind: HouseNoteKindDomain,
        val title: String,
        val body: String,
        val value: String,
        val passwordTyped: Boolean,
        val valueIsPassword: Boolean = false,
    )

    private val inputState = MutableStateFlow<HouseNoteDomain?>(null)
    private var openedNote: HouseNoteDomain? = null

    // A password stays one when the kind changes under it, until something else replaces it.
    private var valueIsPassword: Boolean = false
    private val savedDraft = SavedDraft(
        savedStateHandle = savedStateHandle,
        serializer = NoteDraft.serializer(),
        linkedFields = listOf(
            setOf(
                NoteDraft::kind,
                NoteDraft::title,
                NoteDraft::value,
                NoteDraft::passwordTyped,
                NoteDraft::valueIsPassword,
            ),
        ),
        currentInput = { inputState.value?.toDraft() },
    )
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        NotesState(
            userId = context.userId,
            timeZone = TimeZone.of(context.timeZone),
            today = today(context.timeZone),
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    form = input,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getHouseNotesStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .onEach { result ->
                    showToday(state = state)
                    result.getOrNull()?.let(::restoreForm)
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                notes = result.value.toImmutableList(),
                                loading = false,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toNotesTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getHouseActivityStreamUseCase() }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                activity = result.value,
                                activityLoading = false,
                                activityError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                activityLoading = false,
                                activityError = result.error.toNotesTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getMembersStreamUseCase(householdId = context.id, includeInactive = true)
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                members = result.value,
                            )
                        // Lines still say what happened; House itself reports a failed list.
                        is AppResult.Failure -> this
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        showToday(state = mutableState)
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                loadError = null,
                activityError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onAddNote() {
        logManager.debug(TAG, "📝 onAddNote()")

        if (state.value.busy) return
        val waiting = savedDraft.waitingRecord
        when {
            waiting == null -> openForm(note = newNote(id = newId(), notes = state.value.notes))
            // What was typed before the app was closed comes first.
            waiting.isNew -> restoreForm(notes = state.value.notes)
            else -> loadWaitingRecord()
        }
    }

    override fun onEditNote(note: HouseNoteDomain) {
        logManager.debug(TAG, "📝 onEditNote(note(${note.id}))")

        if (!state.value.busy) openForm(note = note)
    }

    override fun onKindChanged(kind: HouseNoteKindDomain) {
        logManager.debug(TAG, "📝 onKindChanged(kind($kind))")

        changeInput { it.copy(kind = kind) }
    }

    override fun onTitleChanged(value: String) {
        logManager.debug(TAG, "📝 onTitleChanged()")

        changeInput { it.copy(title = value.take(HouseNoteDomain.MAX_TITLE_LENGTH)) }
    }

    override fun onBodyChanged(value: String) {
        logManager.debug(TAG, "📝 onBodyChanged()")

        changeInput { it.copy(body = value.take(HouseNoteDomain.MAX_BODY_LENGTH)) }
    }

    override fun onValueChanged(value: String) {
        logManager.debug(TAG, "📝 onValueChanged()")

        val note = inputState.value ?: return
        if (state.value.busy) return
        valueIsPassword = note.kind == HouseNoteKindDomain.WIFI ||
            (valueIsPassword && sharesText(before = note.value, after = value))
        changeInput { it.copy(value = value.take(HouseNoteDomain.MAX_VALUE_LENGTH)) }
    }

    override fun onSaveNote() {
        logManager.debug(TAG, "📝 onSaveNote()")

        val note = inputState.value ?: return
        if (!state.value.canSave) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                formError = null,
            )
        }
        launch {
            val result = saveHouseNoteUseCase(note = note)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            formError = result.error.toNotesTextResource(),
                        )
                }
            }
            if (result is AppResult.Success) {
                inputState.value = null
                showFeedback(TextResource.Resource(Res.string.notes_saved))
            }
        }
    }

    override fun onCloseForm() {
        logManager.debug(TAG, "📝 onCloseForm()")

        if (state.value.busy) return
        inputState.value = null
        clearFormError()
    }

    override fun onPasswordCopied() {
        logManager.debug(TAG, "📝 onPasswordCopied()")

        showFeedback(TextResource.Resource(Res.string.notes_copied))
    }

    override fun onDeleteNote(note: HouseNoteDomain) {
        logManager.debug(TAG, "📝 onDeleteNote(note(${note.id}))")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = note,
                deleteError = null,
                formError = null,
            )
        }
    }

    override fun onConfirmDelete() {
        logManager.debug(TAG, "📝 onConfirmDelete()")

        val note = state.value.deleting ?: return
        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                deleteError = null,
            )
        }
        launch {
            val result = deleteHouseNoteUseCase(note = note)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            deleting = null,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            deleteError = result.error.toNotesTextResource(),
                        )
                }
            }
            if (result is AppResult.Success) {
                inputState.value = null
                showFeedback(TextResource.Resource(Res.string.notes_deleted))
            }
        }
    }

    override fun onDismissDelete() {
        logManager.debug(TAG, "📝 onDismissDelete()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = null,
                deleteError = null,
            )
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        clearFormError()
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    /** The page may stay open past midnight. */
    private fun showToday(state: MutableStateFlow<NotesState>) {
        val today = today(context.timeZone)
        state.update { oldState ->
            oldState.copy(
                today = today,
            )
        }
    }

    /** Opens the form on [note], with what was typed before the app was closed over it. */
    private fun openForm(note: HouseNoteDomain) {
        openedNote = note
        valueIsPassword = note.kind == HouseNoteKindDomain.WIFI
        val draft = savedDraft.open(
            recordId = note.id,
            isNew = note.isNew,
            initial = note.toDraft(),
        )
        mutableState.update { oldState ->
            oldState.copy(
                formError = null,
                formNotice = if (draft.input.passwordTyped) {
                    TextResource.Resource(Res.string.notes_password_not_kept)
                } else {
                    draft.notice
                },
            )
        }
        val isPassword = draft.input.kind == HouseNoteKindDomain.WIFI ||
            draft.input.valueIsPassword
        valueIsPassword = isPassword
        inputState.value = note.copy(
            kind = draft.input.kind,
            title = draft.input.title,
            body = draft.input.body,
            value = if (isPassword) note.savedPassword() else draft.input.value,
        )
    }

    /** The form opens by itself with the list, so a list that failed is asked for again. */
    private fun loadWaitingRecord() {
        if (!state.value.loading) onRefresh()
    }

    /** A note deleted in the meantime leaves just the page. */
    private fun restoreForm(notes: List<HouseNoteDomain>) {
        val waiting = savedDraft.takeWaitingRecord() ?: return
        val note = notes.firstOrNull { it.id == waiting.id }
        when {
            note != null -> openForm(note = note)
            waiting.isNew -> openForm(note = newNote(id = waiting.id, notes = notes))
        }
    }

    /** The first note is nearly always the one everybody asks for. */
    private fun newNote(id: String, notes: List<HouseNoteDomain>): HouseNoteDomain {
        val hasWifi = notes.any { it.kind == HouseNoteKindDomain.WIFI }
        val kind = if (hasWifi) HouseNoteKindDomain.CONTACT else HouseNoteKindDomain.WIFI
        return HouseNoteDomain(id = id, kind = kind, title = "")
    }

    private fun HouseNoteDomain.savedPassword(): String =
        if (kind == HouseNoteKindDomain.WIFI) value else ""

    private fun HouseNoteDomain.toDraft(): NoteDraft {
        val isPassword = kind == HouseNoteKindDomain.WIFI || valueIsPassword
        val savedPassword = openedNote?.savedPassword()
        return NoteDraft(
            kind = kind,
            title = title.trim(),
            body = body.trim(),
            value = if (isPassword) "" else value.trim(),
            passwordTyped = isPassword && value.isNotEmpty() && value != savedPassword,
            valueIsPassword = isPassword,
        )
    }

    /** Changing a few letters of a password still leaves most of it readable. */
    private fun sharesText(before: String, after: String): Boolean =
        before.commonPrefixWith(after).isNotEmpty() || before.commonSuffixWith(after).isNotEmpty()

    private fun clearFormError() {
        mutableState.update { oldState ->
            oldState.copy(
                formError = null,
            )
        }
    }

    private fun changeInput(change: (note: HouseNoteDomain) -> HouseNoteDomain) {
        if (state.value.busy) return
        inputState.update { oldState -> oldState?.let(change) }
    }

    private fun showFeedback(message: TextResource) {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = message,
            )
        }
        feedbackJob?.cancel()
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            clearFeedback()
        }
    }

    private fun clearFeedback() {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = null,
            )
        }
    }
}
