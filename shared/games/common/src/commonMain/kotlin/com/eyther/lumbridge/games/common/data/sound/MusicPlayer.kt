package com.eyther.lumbridge.games.common.data.sound

/** One tune at a time, round and round. Says nothing while the phone plays music of its own. */
internal expect class MusicPlayer() {
    /**
     * Starts without a sound, until [turnTo].
     *
     * @param m4a a whole file of music.
     * @param length how many samples make one round, from [MusicLoop.START].
     */
    fun play(m4a: ByteArray, length: Int, pace: Float)

    /** @param highest pitch that is let through, in hertz. */
    fun turnTo(volume: Float, highest: Float)

    /** Another tune may be played afterwards. */
    fun stop()
}
