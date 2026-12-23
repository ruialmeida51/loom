package com.eyther.lumbridge.games.common.data.sound

/** Desktop is a development preview, and stays quiet. */
internal actual class SoundPlayer {
    actual fun load(name: String, wav: ByteArray) = Unit

    actual fun play(name: String, volume: Float) = Unit

    actual fun close() = Unit
}
