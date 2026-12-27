package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint

/** Pixel drawings that share one picture, by name. `tools/pixels` makes them. */
@Immutable
class PixelSheet(internal val image: ImageBitmap, private val sprites: Map<String, PixelSprite>) {
    // One for everything faded or tinted, because a new one for each would be hundreds a frame.
    private val paint by lazy { Paint().asPixels() }
    private val tints = mutableMapOf<Color, ColorFilter>()

    val names: Set<String> get() = sprites.keys

    operator fun get(name: String): PixelSprite = sprites.getValue(name)

    // Only good until it is asked for again.
    internal fun paint(alpha: Float, tint: Color?): Paint = paint.also {
        it.alpha = alpha
        it.colorFilter = tint?.let { colour ->
            tints.getOrPut(colour) { ColorFilter.tint(colour) }
        }
    }
}
