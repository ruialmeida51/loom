package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.drink
import com.eyther.lumbridge.games.upstairs.generated.resources.drink_does
import com.eyther.lumbridge.games.upstairs.generated.resources.tea_text
import com.eyther.lumbridge.games.upstairs.generated.resources.tea_title
import com.eyther.lumbridge.games.upstairs.generated.resources.use_quiet
import com.eyther.lumbridge.games.upstairs.generated.resources.use_quiet_does
import com.eyther.lumbridge.games.upstairs.presentation.board.Picture
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TeaPage(
    heals: Int,
    climb: ClimbDomain,
    sprites: SpriteSheet,
    actions: RoomActions,
) {
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(Res.string.tea_title),
        text = stringResource(Res.string.tea_text),
    ) {
        HouseRow(
            modifier = Modifier.testTag("stairs_drink"),
            name = stringResource(Res.string.drink),
            text = stringResource(Res.string.drink_does, heals, climb.life, climb.mostLife),
            picture = { DrawnPicture(sprites = sprites, picture = Picture("mug")) },
            onClick = actions.onTeaDrunk,
        )
        HouseRow(
            name = stringResource(Res.string.use_quiet),
            text = stringResource(Res.string.use_quiet_does),
            picture = { DrawnPicture(sprites = sprites, picture = Picture("item_polish")) },
            onClick = actions.onSharpenOpened,
        )
    }
}
