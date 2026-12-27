package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Where a drawing is on its [PixelSheet], in the pixels it was drawn with.
 *
 * @param anchor the pixel that goes where it is drawn, such as the feet.
 * @param mark one more pixel of it to know, such as where a hat goes.
 */
class PixelSprite(
    val corner: IntOffset,
    val size: IntSize,
    val anchor: IntOffset,
    val mark: IntOffset = anchor,
)
