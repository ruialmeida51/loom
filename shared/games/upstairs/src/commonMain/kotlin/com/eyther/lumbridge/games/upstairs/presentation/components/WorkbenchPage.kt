package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.bench_text
import com.eyther.lumbridge.games.upstairs.generated.resources.lose_card
import com.eyther.lumbridge.games.upstairs.generated.resources.lose_card_does
import com.eyther.lumbridge.games.upstairs.generated.resources.sharpen
import com.eyther.lumbridge.games.upstairs.generated.resources.sharpen_does
import com.eyther.lumbridge.games.upstairs.presentation.board.Picture
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WorkbenchPage(climb: ClimbDomain, sprites: SpriteSheet, actions: RoomActions) {
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(DoorDomain.WORKBENCH.nameText),
        text = stringResource(Res.string.bench_text),
    ) {
        HouseRow(
            modifier = Modifier.testTag("stairs_sharpen"),
            name = stringResource(Res.string.sharpen),
            text = stringResource(Res.string.sharpen_does),
            picture = { DrawnPicture(sprites = sprites, picture = Picture("item_polish")) },
            onClick = actions.onSharpenOpened,
        )
        HouseRow(
            name = stringResource(Res.string.lose_card),
            text = stringResource(Res.string.lose_card_does),
            picture = { DrawnPicture(sprites = sprites, picture = Picture("pan")) },
            onClick = actions.onLoseCardOpened,
        )
    }
}
