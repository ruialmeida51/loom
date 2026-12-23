package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.unlocked_by
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.goalText
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** Something this climb made the house give up. */
@Composable
internal fun UnlockedRow(unlock: UnlockDomain, sprites: SpriteSheet) {
    HouseRow(
        name = stringResource(unlock.nameText),
        text = stringResource(Res.string.unlocked_by, stringResource(unlock.goalText)),
        picture = { DrawnPicture(sprites = sprites, picture = unlock.picture) },
        selected = true,
    )
}
