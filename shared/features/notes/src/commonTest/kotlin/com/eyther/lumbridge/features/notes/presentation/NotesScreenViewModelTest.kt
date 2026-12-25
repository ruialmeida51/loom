package com.eyther.lumbridge.features.notes.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.notes.data.fixtures.HouseActivityFixture
import com.eyther.lumbridge.features.notes.data.fixtures.HouseNotesFixture
import com.eyther.lumbridge.features.notes.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import com.eyther.lumbridge.features.notes.domain.usecase.DeleteHouseNoteUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseActivityStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseNotesStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.SaveHouseNoteUseCase
import com.eyther.lumbridge.features.notes.presentation.viewmodel.NotesScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class NotesScreenViewModelTest {
    private val notes = HouseNotesFixture(notes = listOf(WIFI))
    private val activity = HouseActivityFixture()

    @Test
    fun notesShowWhileWhatIsNewStillLoads() = runTest {
        withViewModel { viewModel ->
            assertEquals(listOf(WIFI), viewModel.state.value.notes)
            assertFalse(viewModel.state.value.loading)
            assertTrue(viewModel.state.value.activityLoading)

            activity.answer.complete(AppResult.Failure(CommonError.NoConnection()))
            runCurrent()
            assertFalse(viewModel.state.value.activityLoading)
            assertNotNull(viewModel.state.value.activityError)
            assertNull(viewModel.state.value.loadError)
        }
    }

    @Test
    fun aFailureDoesNotFollowIntoTheNextNote() = runTest {
        withViewModel { viewModel ->
            notes.result = AppResult.Failure(CommonError.NoConnection())
            viewModel.onEditNote(note = WIFI)
            runCurrent()
            viewModel.onSaveNote()
            runCurrent()
            assertNotNull(viewModel.state.value.formError)

            viewModel.onAddNote()
            runCurrent()
            assertNull(viewModel.state.value.formError)
        }
    }

    @Test
    fun aTypedPasswordIsNeverKeptAndThePersonIsTold() = runTest {
        val phone = SavedStateHandle()
        withViewModel(savedStateHandle = phone) { viewModel ->
            viewModel.onEditNote(note = WIFI)
            viewModel.onTitleChanged("Home and garden")
            viewModel.onValueChanged("new secret")
            runCurrent()
        }
        withViewModel(savedStateHandle = closeApp(phone)) { viewModel ->
            val form = assertNotNull(viewModel.state.value.form)
            assertEquals("Home and garden", form.title)
            assertEquals("secret", form.value)
            assertNotNull(viewModel.state.value.formNotice)
        }
    }

    @Test
    fun aPasswordIsNotKeptUnderAnotherKindEither() = runTest {
        val phone = SavedStateHandle()
        withViewModel(savedStateHandle = phone) { viewModel ->
            viewModel.onEditNote(note = WIFI)
            viewModel.onValueChanged("hunter22")
            viewModel.onKindChanged(HouseNoteKindDomain.CONTACT)
            viewModel.onValueChanged("hunter2")
            runCurrent()
        }
        assertFalse("hunter" in phone.savedStateProvider().saveState().toString())
        val after = closeApp(phone)
        withViewModel(savedStateHandle = after) { viewModel ->
            val form = assertNotNull(viewModel.state.value.form)
            assertEquals(HouseNoteKindDomain.CONTACT, form.kind)
            assertEquals("secret", form.value, "What the home already has comes from the server")
            assertNotNull(viewModel.state.value.formNotice)

            // Something else typed over it is no password.
            viewModel.onValueChanged("912 000 000")
            runCurrent()
        }
        withViewModel(savedStateHandle = closeApp(after)) { viewModel ->
            assertEquals("912 000 000", viewModel.state.value.form?.value)
        }
    }

    @Test
    fun aNumberTurnedIntoAPasswordIsNamedAsLost() = runTest {
        val phone = SavedStateHandle()
        val plumber = HouseNoteDomain(
            id = "plumber",
            kind = HouseNoteKindDomain.CONTACT,
            title = "Plumber",
            value = "912 000 000",
            version = 1,
        )
        notes.notes = listOf(plumber)
        withViewModel(savedStateHandle = phone) { viewModel ->
            viewModel.onEditNote(note = plumber)
            viewModel.onKindChanged(HouseNoteKindDomain.WIFI)
            runCurrent()
        }
        withViewModel(savedStateHandle = closeApp(phone)) { viewModel ->
            assertEquals(HouseNoteKindDomain.WIFI, viewModel.state.value.form?.kind)
            assertEquals("", viewModel.state.value.form?.value)
            assertNotNull(viewModel.state.value.formNotice)
        }
    }

    @Test
    fun aNoteThatHadBeenSavedIsCorrected() = runTest {
        val phone = SavedStateHandle()
        var id = ""
        notes.result = AppResult.Failure(CommonError.NoConnection())
        withViewModel(savedStateHandle = phone) { viewModel ->
            viewModel.onAddNote()
            viewModel.onTitleChanged("Boiler")
            runCurrent()
            viewModel.onSaveNote()
            runCurrent()
            id = viewModel.state.value.form?.id.orEmpty()
        }
        withViewModel(savedStateHandle = closeApp(phone)) { viewModel ->
            assertEquals("Boiler", viewModel.state.value.form?.title)
            assertEquals(id, viewModel.state.value.form?.id)
        }
        // A housemate has changed it since, so only its newest version can be saved over.
        notes.notes = listOf(WIFI.copy(id = id, title = "Heating", version = 2))
        withViewModel(savedStateHandle = closeApp(phone)) { viewModel ->
            assertEquals("Boiler", viewModel.state.value.form?.title)
            assertEquals(2, viewModel.state.value.form?.version)
            assertNotNull(viewModel.state.value.formNotice)
        }
    }

    @Test
    fun aNewContactKeepsItsNumberWhateverANewNoteStartsAsNow() = runTest {
        val phone = SavedStateHandle()
        notes.notes = listOf(WIFI)
        withViewModel(savedStateHandle = phone) { viewModel ->
            viewModel.onAddNote()
            viewModel.onTitleChanged("Plumber")
            viewModel.onValueChanged("912 000 000")
            runCurrent()
        }
        // Without a Wi-Fi note, a new one would start as that.
        notes.notes = emptyList()
        withViewModel(savedStateHandle = closeApp(phone)) { viewModel ->
            val form = assertNotNull(viewModel.state.value.form)
            assertEquals(HouseNoteKindDomain.CONTACT, form.kind)
            assertEquals("912 000 000", form.value)
        }
    }

    private fun closeApp(phone: SavedStateHandle): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )

    private suspend fun TestScope.withViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        block: suspend TestScope.(viewModel: NotesScreenViewModel) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val viewModel = NotesScreenViewModel(
            getHouseNotesStreamUseCase = GetHouseNotesStreamUseCase(notes),
            getHouseActivityStreamUseCase = GetHouseActivityStreamUseCase(activity),
            getMembersStreamUseCase = GetMembersStreamUseCase(MembersFixture(listOf("you"))),
            saveHouseNoteUseCase = SaveHouseNoteUseCase(notes),
            deleteHouseNoteUseCase = DeleteHouseNoteUseCase(notes),
            context = context,
            logManager = LogManager(),
            savedStateHandle = savedStateHandle,
        )
        store.put("notes", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            advanceTimeBy(FIRST_LOAD)
            runCurrent()
            block(viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private val context = HouseholdContextDomain(
        id = "home",
        userId = "you",
        name = "Home",
        currency = "EUR",
        timeZone = "Europe/Lisbon",
    )

    private companion object {
        const val FIRST_LOAD = 300L
        val WIFI = HouseNoteDomain(
            id = "wifi",
            kind = HouseNoteKindDomain.WIFI,
            title = "Home",
            value = "secret",
            version = 1,
        )
    }
}
