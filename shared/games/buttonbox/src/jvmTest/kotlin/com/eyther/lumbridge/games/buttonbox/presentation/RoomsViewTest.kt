package com.eyther.lumbridge.games.buttonbox.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.eyther.lumbridge.games.buttonbox.domain.model.RoomDomain
import com.eyther.lumbridge.games.buttonbox.presentation.components.RoomsView
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RoomsViewTest {
    private var rooms by mutableStateOf(listOf(RoomDomain.SHOP))
    private var isShown by mutableStateOf(true)

    @Test
    fun theRoomADrawerOpenedIsShownOnTheWayBack() = runComposeUiTest {
        setContent {
            // As the pages of the app do it: what is left is kept, and put back later.
            val pages = rememberSaveableStateHolder()
            if (isShown) {
                pages.SaveableStateProvider("box") { RoomsView(rooms = rooms, back = emptyList()) }
            }
        }
        waitForIdle()
        leaveAndComeBack { rooms = RoomDomain.entries }
        onNodeWithTag("box_room_workroom").assertIsSelected()

        onNodeWithTag("box_room_shop").performClick()
        leaveAndComeBack()
        onNodeWithTag("box_room_shop").assertIsSelected()
    }

    private fun ComposeUiTest.leaveAndComeBack(
        meanwhile: () -> Unit = {},
    ) {
        isShown = false
        waitForIdle()
        meanwhile()
        isShown = true
        waitForIdle()
    }
}
