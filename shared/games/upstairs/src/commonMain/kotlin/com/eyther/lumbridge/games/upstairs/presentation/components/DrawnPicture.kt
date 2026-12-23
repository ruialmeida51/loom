package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.presentation.board.Picture
import com.eyther.lumbridge.games.upstairs.presentation.board.drawPicture
import com.eyther.lumbridge.games.upstairs.presentation.board.picture

private const val SPAN = 56f
private const val TILE = 52f

/** One of the game's drawings in a row, on a tile of its colour when it has one. */
@Composable
internal fun DrawnPicture(
    sprites: SpriteSheet,
    picture: Picture,
    modifier: Modifier = Modifier,
    tile: Color? = null,
    hidden: Boolean = false,
) {
    SpriteImage(modifier = modifier.size(56.dp), span = SPAN) { middle ->
        if (tile != null) {
            drawRoundRect(
                color = tile,
                topLeft = middle - Offset(x = TILE / 2, y = TILE / 2),
                size = Size(width = TILE, height = TILE),
                cornerRadius = CornerRadius(14f),
            )
        }
        drawPicture(
            sprites = sprites,
            picture = picture,
            at = middle,
            alpha = if (hidden) 0.25f else 1f,
            tint = if (hidden) Color.White else null,
        )
    }
}
