package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

/**
 * A drawing of a sheet on a page, as large as it fits.
 *
 * @param hidden only its outline can be made out.
 * @param white how much of it is white, for a moment in which it is hit.
 */
@Composable
fun PixelPicture(
    name: String,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    white: () -> Float = { 0f },
) = Canvas(modifier) {
    val sprite = sprites[name]
    val scale = minOf(size.width / sprite.size.width, size.height / sprite.size.height)
    val corner = Offset(
        x = (size.width - sprite.size.width * scale) / 2,
        y = (size.height - sprite.size.height * scale) / 2,
    )
    val at = corner + Offset(x = sprite.anchor.x * scale, y = sprite.anchor.y * scale)
    drawPixels(
        sheet = sprites,
        sprite = sprite,
        at = at,
        scale = scale,
        alpha = if (hidden) HIDDEN_ALPHA else 1f,
        tint = if (hidden) Color.White else null,
    )
    val bright = white()
    if (bright > 0) {
        drawPixels(
            sheet = sprites,
            sprite = sprite,
            at = at,
            scale = scale,
            alpha = bright,
            tint = Color.White,
        )
    }
}

private const val HIDDEN_ALPHA = 0.2f
