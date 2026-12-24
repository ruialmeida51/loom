package com.eyther.lumbridge.core.viewmodel

import androidx.lifecycle.SavedStateHandle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.Serializable

class SavedDraftTest {
    @Serializable
    private data class Form(val title: String = "", val amount: String = "")

    private var input: Form? = null

    @Test
    fun aNewRecordComesBackAsItWasLeftUnderItsOwnId() {
        val draft = draftOf(phone)
        draft.open(recordId = "a", isNew = true, initial = Form(amount = "5"))
        input = Form(title = "Fish", amount = "5")

        val restored = draftOf(closeApp(phone))
        assertEquals("a", restored.restoredRecordId)
        assertTrue(restored.restoresNewRecord)
        val opened = restored.open(recordId = "a", isNew = true, initial = Form())
        assertEquals(Form(title = "Fish", amount = "5"), opened.input)
        assertNull(opened.notice)
        assertNull(restored.restoredRecordId)
    }

    @Test
    fun anEditedRecordKeepsWhatOthersChangedAndSaysSo() {
        val draft = draftOf(phone)
        draft.open(recordId = "a", isNew = false, initial = Form(title = "Old", amount = "5"))
        input = Form(title = "Mine", amount = "5")

        val opened = draftOf(closeApp(phone))
            .open(recordId = "a", isNew = false, initial = Form(title = "Old", amount = "9"))
        assertEquals(Form(title = "Mine", amount = "9"), opened.input)
        assertNotNull(opened.notice)
    }

    @Test
    fun anUntouchedEditShowsTheNewestRecordWithoutANotice() {
        val draft = draftOf(phone)
        input = Form(title = "Old")
        draft.open(recordId = "a", isNew = false, initial = Form(title = "Old"))

        val newest = Form(title = "Theirs")
        val opened = draftOf(closeApp(phone))
            .open(recordId = "a", isNew = false, initial = newest)
        assertEquals(newest, opened.input)
        assertNull(opened.notice)
    }

    @Test
    fun anotherRecordNeverTakesTheDraft() {
        val draft = draftOf(phone)
        draft.open(recordId = "a", isNew = true, initial = Form())
        input = Form(title = "Mine")

        val opened = draftOf(closeApp(phone))
            .open(recordId = "b", isNew = true, initial = Form())
        assertEquals(Form(), opened.input)
    }

    @Test
    fun aFormThatHasNotLoadedYetKeepsTheDraftForNextTime() {
        val draft = draftOf(phone)
        draft.open(recordId = "a", isNew = true, initial = Form())
        input = Form(title = "Mine")

        val reopened = closeApp(phone)
        draftOf(reopened)
        input = Form()
        assertEquals(Form(title = "Mine"), draftOf(closeApp(reopened)).restoredInput)
    }

    @Test
    fun aClosedFormAndOneThatIsTooLongLeaveNothing() {
        val draft = draftOf(phone)
        draft.open(recordId = "a", isNew = true, initial = Form())
        input = null
        assertNull(draftOf(closeApp(phone)).restoredRecordId)
        input = Form(title = "x".repeat(100_000))
        assertNull(draftOf(closeApp(phone)).restoredRecordId)
    }

    @Test
    fun aSavedFormSaysSoAfterwards() {
        val draft = draftOf(phone)
        draft.open(recordId = "a", isNew = true, initial = Form())
        input = Form(title = "Mine")
        assertFalse(draftOf(closeApp(phone)).wasFinished)
        draft.finish()
        assertTrue(draftOf(closeApp(phone)).wasFinished)
    }

    private val phone = SavedStateHandle()

    private fun draftOf(savedStateHandle: SavedStateHandle): SavedDraft<Form> =
        SavedDraft(
            savedStateHandle = savedStateHandle,
            serializer = Form.serializer(),
            currentInput = { input },
        )

    /** What [before] had saved, as the next start of the app gets it. */
    private fun closeApp(before: SavedStateHandle): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = before.savedStateProvider().saveState(),
            defaultState = null,
        )
}
