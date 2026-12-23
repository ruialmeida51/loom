package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale

/**
 * A drawing on an ordinary page, outside a board.
 *
 * @param span how many board units fit across the picture's height.
 * @param draw is given the middle of the picture.
 */
@Composable
fun SpriteImage(
    span: Float,
    modifier: Modifier = Modifier,
    draw: DrawScope.(middle: Offset) -> Unit,
) {
    Canvas(modifier) {
        val unit = size.height / span
        scale(scale = unit, pivot = Offset.Zero) {
            draw(Offset(x = size.width / unit / 2, y = span / 2))
        }
    }
}
