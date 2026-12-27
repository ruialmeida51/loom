package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

/** Pixel drawings that share one picture, by name. `tools/pixels` makes them. */
@Immutable
class PixelSheet(internal val image: ImageBitmap, private val sprites: Map<String, PixelSprite>) {
    val names: Set<String> get() = sprites.keys

    operator fun get(name: String): PixelSprite = sprites.getValue(name)
}
