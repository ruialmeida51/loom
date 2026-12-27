package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels

/**
 * One of the game's drawings, as large as it fits.
 *
 * @param hidden only its outline can be made out.
 */
@Composable
internal fun PixelPicture(
    name: String,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
) = Canvas(modifier) {
    val sprite = sprites[name]
    val scale = minOf(size.width / sprite.size.width, size.height / sprite.size.height)
    val corner = Offset(
        x = (size.width - sprite.size.width * scale) / 2,
        y = (size.height - sprite.size.height * scale) / 2,
    )
    drawPixels(
        sheet = sprites,
        sprite = sprite,
        at = corner + Offset(x = sprite.anchor.x * scale, y = sprite.anchor.y * scale),
        scale = scale,
        alpha = if (hidden) HIDDEN_ALPHA else 1f,
        tint = if (hidden) Color.White else null,
    )
}

private const val HIDDEN_ALPHA = 0.2f
