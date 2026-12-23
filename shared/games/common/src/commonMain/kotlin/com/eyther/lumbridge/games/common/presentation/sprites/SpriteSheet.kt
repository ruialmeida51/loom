package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.runtime.Immutable

/** Every drawing of one file, by name. */
@Immutable
class SpriteSheet(private val sprites: Map<String, Sprite>) {
    val names: Set<String> get() = sprites.keys

    operator fun get(name: String): Sprite = sprites.getValue(name)

    operator fun plus(other: SpriteSheet): SpriteSheet = SpriteSheet(sprites + other.sprites)
}
