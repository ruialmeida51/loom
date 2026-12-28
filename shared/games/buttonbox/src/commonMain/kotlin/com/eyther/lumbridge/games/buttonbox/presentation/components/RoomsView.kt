package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.RoomDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain
import com.eyther.lumbridge.games.buttonbox.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** The room being filled, and the way back to the ones that are done. */
@Composable
internal fun RoomsView(rooms: List<RoomDomain>, back: List<ShopPieceDomain>) {
    // A room that has only just opened is the one to look at, also on the way back from its drawer.
    var room by key(rooms.size) {
        rememberSaveable { mutableStateOf(rooms.last()) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        RoomPicture(room = room, back = back)
        if (rooms.size > 1) {
            SegmentedTabs(
                tabs = rooms.map { SegmentedTab(stringResource(it.nameText), it.tag) },
                selectedIndex = rooms.indexOf(room),
                onSelect = { index -> room = rooms[index] },
            )
        }
    }
}

private val RoomDomain.tag: String get() = "box_room_${name.lowercase()}"
