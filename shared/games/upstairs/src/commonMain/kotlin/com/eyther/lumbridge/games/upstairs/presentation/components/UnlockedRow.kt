package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.unlocked_by
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.goalText
import com.eyther.lumbridge.games.upstairs.presentation.text.unlockName
import org.jetbrains.compose.resources.stringResource

/** Something this climb made the house give up. */
@Composable
internal fun UnlockedRow(unlock: UnlockDomain, sprites: SpriteSheet) = GameRow(
    title = unlockName(unlock),
    text = stringResource(Res.string.unlocked_by, goalText(unlock)),
    marked = true,
    picture = { modifier ->
        DrawnPicture(modifier = modifier, sprites = sprites, picture = unlock.picture)
    },
)
