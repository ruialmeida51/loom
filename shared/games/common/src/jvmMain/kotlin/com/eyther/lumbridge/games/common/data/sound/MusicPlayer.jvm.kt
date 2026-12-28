package com.eyther.lumbridge.games.common.data.sound

/** Desktop is a development preview, and stays quiet. */
internal actual class MusicPlayer {
    actual fun play(m4a: ByteArray, length: Int, pace: Float) = Unit

    actual fun turnTo(volume: Float, highest: Float) = Unit

    actual fun stop() = Unit
}
