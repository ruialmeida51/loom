package com.eyther.lumbridge.core.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.savedstate.SavedState
import androidx.savedstate.read
import androidx.savedstate.savedState
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.ui_changed_while_away
import com.eyther.lumbridge.core.presentation.resources.TextResource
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
 * come back to is the one they left. A form calls [open] with what it would show and [finish] once
 * it is saved; nothing in between needs reporting. Photos never belong in [T].
 *
 * @param currentInput Read only while the app goes to the background; null while no form is open.
 */
class SavedDraft<T : Any>(
    savedStateHandle: SavedStateHandle,
    private val serializer: KSerializer<T>,
    private val currentInput: () -> T?,
) {
    private var restored: SavedDraftContent? = savedStateHandle
        .get<SavedState>(STATE_KEY)
        ?.read { getStringOrNull(CONTENT_KEY) }
        ?.let { text ->
            decodeOrNull(
                strategy = SavedDraftContent.serializer(),
                element = json.parseToJsonElement(text),
            )
        }
    private var opened: SavedDraftContent? = null
    private var finished: Boolean = false

    // The record whose form waits to be opened again.
    val restoredRecordId: String?
        get() = restored?.recordId
    val restoresNewRecord: Boolean
        get() = restored?.isNew == true
    val restoredInput: T?
        get() = restored?.let { decodeOrNull(strategy = serializer, element = it.input) }

    // The app was closed after saving, before the form had left the screen.
    val wasFinished: Boolean = restored?.finished == true

    init {
        savedStateHandle.setSavedStateProvider(STATE_KEY) {
            savedState { content()?.let { putString(CONTENT_KEY, it) } }
        }
    }

    /**
     * What the form of [recordId] starts with. A new record comes back as it was left. One that
     * was being edited is [initial] with only the person's own changes over it, and a notice when
     * it is no longer what they had started from.
     */
    fun open(recordId: String, isNew: Boolean, initial: T): OpenedDraft<T> {
        val before = restored
        restored = null
        val start = json.encodeToJsonElement(serializer, initial).jsonObject
        opened = SavedDraftContent(
            recordId = recordId,
            isNew = isNew,
            start = start,
            input = start,
        )
        val unchanged = OpenedDraft(input = initial)
        if (before == null || before.recordId != recordId) return unchanged
        val changes = if (isNew) {
            before.input
        } else {
            before.input.filter { (field, value) -> before.start[field] != value }
        }
        val input = decodeOrNull(strategy = serializer, element = JsonObject(start + changes))
        if (input == null || changes.isEmpty()) return unchanged
        val changedElsewhere = !isNew && before.start != start
        return OpenedDraft(
            input = input,
            notice = if (changedElsewhere) {
                TextResource.Resource(Res.string.ui_changed_while_away)
            } else {
                null
            },
        )
    }

    /** Nothing to go back to: the record is gone. */
    fun discardRestored() {
        restored = null
    }

    fun finish() {
        finished = true
    }

    private fun content(): String? {
        // A form that hasn't loaded yet leaves what was kept before as it is.
        val content = when (val open = opened) {
            null -> restored
            else -> currentInput()?.let { input ->
                open.copy(
                    input = json.encodeToJsonElement(serializer, input).jsonObject,
                    finished = finished,
                )
            }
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

/** @param notice Shown over the form, which then holds somebody else's changes too. */
data class OpenedDraft<T : Any>(
    val input: T,
    val notice: TextResource? = null,
)

/** [start] is what the form opened with and [input] what it held last. */
@Serializable
private data class SavedDraftContent(
    val recordId: String,
    val isNew: Boolean,
    val start: JsonObject,
    val input: JsonObject,
    val finished: Boolean = false,
)
