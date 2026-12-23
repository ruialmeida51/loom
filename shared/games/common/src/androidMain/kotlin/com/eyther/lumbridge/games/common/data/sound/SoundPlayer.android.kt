package com.eyther.lumbridge.games.common.data.sound

import android.media.AudioAttributes
import android.media.SoundPool
import com.eyther.lumbridge.core.data.local.PlatformStorage
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

private const val AT_ONCE = 8

internal actual class SoundPlayer {
    private val loaded = ConcurrentHashMap<String, Int>()
    private val folder = File(PlatformStorage.applicationContext.cacheDir, "game-sounds")
    private val pool = SoundPool.Builder()
        .setMaxStreams(AT_ONCE)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    // The pool only reads files.
    actual fun load(name: String, wav: ByteArray) {
        val file = File(folder, "$name.wav")
        try {
            folder.mkdirs()
            file.writeBytes(wav)
        } catch (_: IOException) {
            // A full phone plays on without this noise.
            return
        }
        loaded[name] = pool.load(file.path, 1)
    }

    actual fun play(name: String, volume: Float) {
        val id = loaded[name] ?: return
        pool.play(id, volume, volume, 1, 0, 1f)
    }

    actual fun close() = pool.release()
}
