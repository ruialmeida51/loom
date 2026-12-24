package com.eyther.lumbridge.games.common.data.sound

/** Desktop is a development preview, and stays quiet. */
internal actual class MusicPlayer {
    actual fun play(name: String, m4a: ByteArray, volume: Float) = Unit

    actual fun turnTo(volume: Float) = Unit

    actual fun stop() = Unit
}
