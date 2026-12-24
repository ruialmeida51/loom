package com.eyther.lumbridge.games.common.data.sound

/** One tune at a time, round and round. Says nothing while the phone plays music of its own. */
internal expect class MusicPlayer() {
    /** @param m4a a whole file of music. */
    fun play(name: String, m4a: ByteArray, volume: Float)

    fun turnTo(volume: Float)

    /** Another tune may be played afterwards. */
    fun stop()
}
