package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.doesText
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun KeepsakeRow(
    keepsake: KeepsakeDomain,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
    end: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    HouseRow(
        modifier = modifier,
        name = stringResource(keepsake.nameText),
        text = stringResource(keepsake.doesText),
        picture = { DrawnPicture(sprites = sprites, picture = keepsake.picture) },
        end = end,
        enabled = enabled,
        onClick = onClick,
    )
}
