package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.shedwar.presentation.board.sprite

/** One drawing on a control, as large as fits. */
@Composable
internal fun DockPicture(
    sprites: SpriteSheet,
    sprite: String,
    span: Float,
    modifier: Modifier = Modifier,
) {
    SpriteImage(modifier = modifier, span = span) { middle ->
        drawSprite(sprite = sprites[sprite], at = middle)
    }
}
