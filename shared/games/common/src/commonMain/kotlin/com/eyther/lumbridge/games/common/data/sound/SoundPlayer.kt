package com.eyther.lumbridge.games.common.data.sound

/** Plays short noises over whatever else the phone is playing. */
internal expect class SoundPlayer() {
    /** @param wav a whole sound file. */
    fun load(name: String, wav: ByteArray)

    /** Does nothing when [name] has not been loaded. */
    fun play(name: String, volume: Float)

    fun close()
}
