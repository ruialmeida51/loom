package com.eyther.lumbridge.core.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.savedstate.SavedState
import androidx.savedstate.read
import androidx.savedstate.savedState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.ui_changed_while_away
import com.eyther.lumbridge.core.presentation.resources.TextResource
import kotlin.reflect.KProperty1
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

private const val STATE_KEY = "form_draft"
private const val CONTENT_KEY = "content"

// Android has about 1 MB for the whole app here, and closes an app that asks for more.
private const val MAX_LENGTH = 60_000

/**
 * Keeps what somebody typed when the system closes the app in the background, so the form they
 * come back to is the one they left. A page calls [openOnce], and a sheet [open], with what the
 * form would show. Saving calls [markSaving], and a page [markSaved] once it is done, as it is
 * still there until it has been left; a sheet just closes. Photos, passwords and codes never
 * belong in [T].
 *
 * @param linkedFields Fields that only mean something together, such as an amount and its
 * currency. Changing one of an existing record keeps the whole group as the person left it.
 * @param followingFields Fields of a new record that nobody has to choose, such as everybody in
 * the split. Untouched, they take what the form would show today; the rest stays as it was left.
 * @param currentInput Read only while the app goes to the background; null while no form is open.
 */
class SavedDraft<T : Any>(
    savedStateHandle: SavedStateHandle,
    private val serializer: KSerializer<T>,
    linkedFields: List<Set<KProperty1<T, *>>> = emptyList(),
    followingFields: Set<KProperty1<T, *>> = emptySet(),
    private val currentInput: () -> T?,
) {
    private val linkedNames: List<Set<String>> = linkedFields.map { group ->
        group.map { it.name }.toSet()
    }
    private val followingNames: Set<String> = followingFields.map { it.name }.toSet()
    private var restored: SavedDraftContent? = savedStateHandle
        .get<SavedState>(STATE_KEY)
        ?.read { getStringOrNull(CONTENT_KEY) }
        ?.let { text ->
            decodeOrNull(
                strategy = SavedDraftContent.serializer(),
                element = json.parseToJsonElement(text),
            )
        }
    private var handedOver: Boolean = false
    private var opened: OpenedForm? = null
    private var saving: SavingContent? = null
    private var saved: Boolean = false

    val restoredInput: T?
        get() = restored?.let { decodeOrNull(strategy = serializer, element = it.input) }

    // The app was closed after saving, before the form had left the screen.
    val wasSaved: Boolean = restored?.saved == true

    // The server may have the record, even one that was new: its answer never came. Look it up
    // before opening the form.
    val mayBeOnServer: Boolean = restored?.let { !it.isNew || it.saving != null } == true

    init {
        savedStateHandle.setSavedStateProvider(STATE_KEY) {
            savedState { content()?.let { putString(CONTENT_KEY, it) } }
        }
    }

    /** The id a page gives the record it adds: the same one again after the app was closed. */
    fun newRecordId(): String = restored?.recordId ?: newId()

    // The record whose sheet was open when the app was closed, until its page has taken it.
    val waitingRecord: WaitingRecord?
        get() =
            if (handedOver) null
            else restored?.let { WaitingRecord(id = it.recordId, isNew = it.isNew) }

    /** [waitingRecord], for its page to open. Once. */
    fun takeWaitingRecord(): WaitingRecord? {
        val waiting = waitingRecord
        handedOver = true
        return waiting
    }

    /** [open] for a page's one form: null when it is open already, so typing is left alone. */
    fun openOnce(recordId: String, isNew: Boolean, initial: T): OpenedDraft<T>? =
        if (opened == null) open(recordId = recordId, isNew = isNew, initial = initial) else null

    /**
     * What the form of [recordId] starts with: [initial], with the person's own changes from
     * before the app was closed over it.
     *
     * @param isNew The server doesn't have the record.
     */
    fun open(recordId: String, isNew: Boolean, initial: T): OpenedDraft<T> {
        val kept = restored
        val start = initial.toJson()
        restored = null
        saving = null
        saved = false
        opened = OpenedForm(recordId = recordId, isNew = isNew, start = start)
        if (kept == null || kept.recordId != recordId) return OpenedDraft(input = initial)
        if (kept.saved) return OpenedDraft(input = initial, isSaved = true)

        val arrived = kept.savingThatArrived(isNew = isNew, newest = start)
        val typed = if (isNew) kept.newRecordFields() else changedFields(
            from = arrived?.input ?: kept.start,
            to = kept.input,
        )
        if (typed.isEmpty()) return OpenedDraft(input = initial, isSaved = arrived != null)
        val input = decodeOrNull(strategy = serializer, element = JsonObject(start + typed))
            ?: return OpenedDraft(input = initial)
        val changedByOthers = !isNew && (arrived?.record ?: kept.start) != start
        return OpenedDraft(
            input = input,
            notice = if (changedByOthers) {
                TextResource.Resource(Res.string.ui_changed_while_away)
            } else {
                null
            },
        )
    }

    /** The form now starts from [initial], as when a new record moves to another account. */
    fun startFrom(initial: T) {
        opened = opened?.copy(start = initial.toJson())
    }

    /** [record] is on its way to the server, in the words the form would show it with. */
    fun markSaving(record: T) {
        val input = currentInput() ?: return
        saving = SavingContent(record = record.toJson(), input = input.toJson())
    }

    fun markSaved() {
        saved = true
    }

    private fun T.toJson(): JsonObject = json.encodeToJsonElement(serializer, this).jsonObject

    /** Counts once a new record is there, or when an edited one says what was sent. */
    private fun SavedDraftContent.savingThatArrived(
        isNew: Boolean,
        newest: JsonObject,
    ): SavingContent? {
        val sent = saving
        if (sent == null || isNew) return null
        val showsEdit = sent.record != start && sent.record == newest
        return if (this.isNew || showsEdit) sent else null
    }

    /** All of a new record, as today's defaults may no longer be the ones it was typed over. */
    private fun SavedDraftContent.newRecordFields(): Map<String, JsonElement> =
        if (input == start) emptyMap()
        else input.filterNot { (field, value) -> field in followingNames && start[field] == value }

    private fun changedFields(from: JsonObject, to: JsonObject): Map<String, JsonElement> {
        val changed = to.filter { (field, value) -> from[field] != value }.keys
        val groups = linkedNames.filter { group -> group.any { it in changed } }
        return to.filterKeys { field -> field in changed || groups.any { field in it } }
    }

    private fun content(): String? {
        val form = opened
        val content = when {
            form != null ->
                currentInput()?.let { input ->
                    SavedDraftContent(
                        recordId = form.recordId,
                        isNew = form.isNew,
                        start = form.start,
                        input = input.toJson(),
                        saving = saving,
                        saved = saved,
                    )
                }
            handedOver -> null
            // A form that hasn't loaded yet leaves what was kept before as it is.
            else -> restored
        }
        val text = content?.let { json.encodeToString(SavedDraftContent.serializer(), it) }
        return if (text == null || text.length > MAX_LENGTH) null else text
    }

    /** Another version of the app may have written it. */
    private fun <R> decodeOrNull(strategy: DeserializationStrategy<R>, element: JsonElement): R? =
        try {
            json.decodeFromJsonElement(strategy, element)
        } catch (_: SerializationException) {
            null
        }

    private companion object {
        val json = Json { encodeDefaults = true }
    }
}

/**
 * @param notice Shown over the form, which then holds somebody else's changes too.
 * @param isSaved The record was saved after all, just as it was typed: the form is done.
 */
data class OpenedDraft<T : Any>(
    val input: T,
    val notice: TextResource? = null,
    val isSaved: Boolean = false,
)

data class WaitingRecord(val id: String, val isNew: Boolean)

private data class OpenedForm(val recordId: String, val isNew: Boolean, val start: JsonObject)

/** [start] is what the form opened with and [input] what it held last. */
@Serializable
private data class SavedDraftContent(
    val recordId: String,
    val isNew: Boolean,
    val start: JsonObject,
    val input: JsonObject,
    val saving: SavingContent? = null,
    val saved: Boolean = false,
)

/** [record] is what was sent, as the form would show it, and [input] what was typed then. */
@Serializable
private data class SavingContent(val record: JsonObject, val input: JsonObject)
