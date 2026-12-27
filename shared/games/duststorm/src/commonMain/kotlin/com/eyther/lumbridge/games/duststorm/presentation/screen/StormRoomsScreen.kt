package com.eyther.lumbridge.games.duststorm.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.text.oneDecimal
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.find
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.dawned
import com.eyther.lumbridge.games.duststorm.generated.resources.room_dawned
import com.eyther.lumbridge.games.duststorm.generated.resources.room_pays
import com.eyther.lumbridge.games.duststorm.generated.resources.room_worth
import com.eyther.lumbridge.games.duststorm.generated.resources.where
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.components.StormRow
import com.eyther.lumbridge.games.duststorm.presentation.components.rememberStormSprites
import com.eyther.lumbridge.games.duststorm.presentation.text.aboutText
import com.eyther.lumbridge.games.duststorm.presentation.text.duration
import com.eyther.lumbridge.games.duststorm.presentation.text.lockedText
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormHostViewModelContract
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

@Composable
fun StormRoomsScreen(viewModel: StormHostViewModelContract, onBack: () -> Unit) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    StormRoomsInnerScreen(
        save = state.save,
        sprites = rememberStormSprites(),
        onBack = onBack,
        onRoom = { room ->
            viewModel.onRoom(room)
            onBack()
        },
    )
}

@Composable
private fun StormRoomsInnerScreen(
    save: StormSaveDomain?,
    sprites: PixelSheet?,
    onBack: () -> Unit,
    onRoom: (room: StormRoomDomain) -> Unit,
) {
    if (save == null || sprites == null) return
    GameScaffold(title = stringResource(Res.string.where), onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("storm_rooms")
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            for (room in StormRoomDomain.entries) {
                val found = save.has(room)
                StormRow(
                    title = stringResource(room.nameText),
                    text = lockedText(find = room.find, save = save)
                        ?: stringResource(room.aboutText),
                    tag = if (found) roomTag(room = room, save = save) else null,
                    marked = room == save.room,
                    enabled = found,
                    onClick = { onRoom(room) },
                    picture = {
                        PixelPicture(
                            modifier = Modifier
                                .size(width = 96.dp, height = 72.dp)
                                .clip(MaterialTheme.shapes.medium),
                            name = room.sprite,
                            sprites = sprites,
                        )
                    },
                )
            }
        }
    }
}

// What it pays, and how far somebody has got there.
@Composable
private fun roomTag(room: StormRoomDomain, save: StormSaveDomain): String {
    // Rounded first, because the text only cuts off what is left.
    val pay = oneDecimal((room.pay * 10).roundToInt() / 10.0)
    val worth = stringResource(Res.string.room_worth, pay)
    val longest = save.lastedIn(room)
    return when {
        save.hasDawned(room) -> stringResource(
            Res.string.room_dawned,
            worth,
            stringResource(Res.string.dawned),
        )
        longest > 0 -> stringResource(Res.string.room_pays, worth, duration(longest))
        else -> worth
    }
}
