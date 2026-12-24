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
    private data class Form(
        val title: String = "",
        val amount: String = "",
        val currency: String = "EUR",
        val people: Set<String> = setOf("you"),
    )

    private var input: Form? = null

    @Test
    fun aNewRecordComesBackUnderItsOwnIdOverFreshDefaults() {
        draftOf(phone).open(recordId = "a", isNew = true, initial = Form())
        input = Form(title = "Fish")

        val restored = draftOf(closeApp(phone))
        assertEquals("a", restored.newRecordId())
        // Somebody joined in the meantime, and the person had left who is in it alone.
        val fresh = Form(people = setOf("you", "alex"))
        val opened = restored.open(recordId = "a", isNew = true, initial = fresh)
        assertEquals(fresh.copy(title = "Fish"), opened.input)
        assertNull(opened.notice)
    }

    @Test
    fun aNewRecordKeepsWhatItWasTypedOverWhenTheDefaultsChange() {
        draftOf(phone).open(recordId = "a", isNew = true, initial = Form(currency = "EUR"))
        input = Form(title = "Fish", currency = "EUR", people = setOf("alex"))

        val fresh = Form(currency = "GBP", people = setOf("you", "alex"))
        val opened = draftOf(closeApp(phone)).open(recordId = "a", isNew = true, initial = fresh)
        assertEquals(input, opened.input)
    }

    @Test
    fun anEditedRecordKeepsWhatOthersChangedAndSaysSo() {
        val before = Form(title = "Old", amount = "5")
        draftOf(phone).open(recordId = "a", isNew = false, initial = before)
        input = before.copy(title = "Mine")

        val opened = draftOf(closeApp(phone))
            .open(recordId = "a", isNew = false, initial = before.copy(amount = "9"))
        assertEquals(Form(title = "Mine", amount = "9"), opened.input)
        assertNotNull(opened.notice)
    }

    @Test
    fun fieldsThatBelongTogetherStayAsThePersonLeftThem() {
        val before = Form(title = "Old", amount = "5")
        draftOf(phone).open(recordId = "a", isNew = false, initial = before)
        input = before.copy(amount = "12")

        val theirs = Form(title = "Theirs", amount = "10", currency = "GBP")
        val opened = draftOf(closeApp(phone))
            .open(recordId = "a", isNew = false, initial = theirs)
        assertEquals(Form(title = "Theirs", amount = "12", currency = "EUR"), opened.input)
        assertNotNull(opened.notice)
    }

    @Test
    fun anUntouchedEditShowsTheNewestRecordWithoutANotice() {
        input = Form(title = "Old")
        draftOf(phone).open(recordId = "a", isNew = false, initial = Form(title = "Old"))

        val newest = Form(title = "Theirs")
        val opened = draftOf(closeApp(phone))
            .open(recordId = "a", isNew = false, initial = newest)
        assertEquals(OpenedDraft(input = newest), opened)
    }

    @Test
    fun anotherRecordNeverTakesTheDraft() {
        draftOf(phone).open(recordId = "a", isNew = true, initial = Form())
        input = Form(title = "Mine")

        val opened = draftOf(closeApp(phone))
            .open(recordId = "b", isNew = true, initial = Form())
        assertEquals(Form(), opened.input)
    }

    @Test
    fun aFormThatHasNotLoadedYetKeepsTheDraftForNextTime() {
        draftOf(phone).open(recordId = "a", isNew = true, initial = Form())
        input = Form(title = "Mine")

        val reopened = closeApp(phone)
        draftOf(reopened)
        input = Form()
        assertEquals(Form(title = "Mine"), draftOf(closeApp(reopened)).restoredInput)
    }

    @Test
    fun aClosedFormAndOneThatIsTooLongLeaveNothing() {
        draftOf(phone).open(recordId = "a", isNew = true, initial = Form())
        input = null
        assertNull(draftOf(closeApp(phone)).restoredInput)
        input = Form(title = "x".repeat(100_000))
        assertNull(draftOf(closeApp(phone)).restoredInput)
    }

    @Test
    fun aPageOpensItsFormOnceAndASheetIsHandedOverOnce() {
        val draft = draftOf(phone)
        assertNotNull(draft.openOnce(recordId = "a", isNew = true, initial = Form()))
        assertNull(draft.openOnce(recordId = "a", isNew = true, initial = Form()))
        input = Form(title = "Mine")

        val reopened = closeApp(phone)
        val restored = draftOf(reopened)
        assertEquals(WaitingRecord(id = "a", isNew = true), restored.waitingRecord)
        assertEquals(WaitingRecord(id = "a", isNew = true), restored.takeWaitingRecord())
        assertNull(restored.takeWaitingRecord())
        // Its page found nothing to open, so nothing waits any longer.
        assertNull(draftOf(closeApp(reopened)).takeWaitingRecord())
    }

    @Test
    fun aSavedFormSaysSoAfterwards() {
        val draft = draftOf(phone)
        draft.open(recordId = "a", isNew = true, initial = Form())
        input = Form(title = "Mine")
        assertFalse(draftOf(closeApp(phone)).wasSaved)
        draft.markSaved()
        assertTrue(draftOf(closeApp(phone)).wasSaved)
    }

    @Test
    fun aNewRecordWhoseAnswerNeverCameIsDoneOnceItIsFound() {
        saveInTheBackground(isNew = true, before = Form(), typed = Form(title = "Mine "))

        val restored = draftOf(closeApp(phone))
        assertTrue(restored.mayBeOnServer)
        val opened = restored.open(recordId = "a", isNew = false, initial = Form(title = "Mine"))
        assertTrue(opened.isSaved)
        assertNull(opened.notice)
    }

    @Test
    fun aNewRecordThatNeverArrivedIsStillNew() {
        saveInTheBackground(isNew = true, before = Form(), typed = Form(title = "Mine"))

        val opened = draftOf(closeApp(phone))
            .open(recordId = "a", isNew = true, initial = Form())
        assertFalse(opened.isSaved)
        assertEquals(Form(title = "Mine"), opened.input)
    }

    @Test
    fun whatWasCorrectedAfterALostAnswerBecomesAnEdit() {
        saveInTheBackground(isNew = true, before = Form(), typed = Form(title = "Mine"))
        input = Form(title = "Mine, corrected")

        val opened = draftOf(closeApp(phone))
            .open(recordId = "a", isNew = false, initial = Form(title = "Mine"))
        assertFalse(opened.isSaved)
        assertEquals(Form(title = "Mine, corrected"), opened.input)
        assertNull(opened.notice)
    }

    @Test
    fun anEditIsDoneOnlyWhenTheNewestVersionSaysTheSame() {
        val before = Form(title = "Old")
        saveInTheBackground(isNew = false, before = before, typed = Form(title = "Mine "))

        val arrived = draftOf(closeApp(phone))
            .open(recordId = "a", isNew = false, initial = Form(title = "Mine"))
        assertEquals(OpenedDraft(input = Form(title = "Mine"), isSaved = true), arrived)
        val lost = draftOf(closeApp(phone)).open(recordId = "a", isNew = false, initial = before)
        assertFalse(lost.isSaved)
        assertEquals(Form(title = "Mine "), lost.input)
        assertNull(lost.notice)
    }

    private val phone = SavedStateHandle()

    /** The app is closed before the answer to a save is in. */
    private fun saveInTheBackground(isNew: Boolean, before: Form, typed: Form) {
        val draft = draftOf(phone)
        draft.open(recordId = "a", isNew = isNew, initial = before)
        input = typed
        draft.markSaving(record = typed.copy(title = typed.title.trim()))
    }

    private fun draftOf(savedStateHandle: SavedStateHandle): SavedDraft<Form> =
        SavedDraft(
            savedStateHandle = savedStateHandle,
            serializer = Form.serializer(),
            linkedFields = listOf(setOf(Form::amount, Form::currency)),
            followingFields = setOf(Form::people),
            currentInput = { input },
        )

    /** What [before] had saved, as the next start of the app gets it. */
    private fun closeApp(before: SavedStateHandle): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = before.savedStateProvider().saveState(),
            defaultState = null,
        )
}
