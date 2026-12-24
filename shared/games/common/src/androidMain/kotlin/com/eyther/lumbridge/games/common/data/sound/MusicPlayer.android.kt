package com.eyther.lumbridge.games.common.data.sound

import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import com.eyther.lumbridge.core.data.local.PlatformStorage
import java.io.File
import java.io.IOException

internal actual class MusicPlayer {
    private val context = PlatformStorage.applicationContext
    private val folder = File(context.cacheDir, "game-music")
    private var player: MediaPlayer? = null

    actual fun play(name: String, m4a: ByteArray, volume: Float) {
        if (hasMusicOfItsOwn()) return
        val next = MediaPlayer()
        try {
            // The player only reads files.
            folder.mkdirs()
            val file = File(folder, "$name.m4a")
            file.writeBytes(m4a)
            next.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            next.setDataSource(file.path)
            next.isLooping = true
            next.setVolume(volume, volume)
            next.prepare()
            next.start()
            player = next
        } catch (_: IOException) {
            // A full phone plays on without the tune.
            next.release()
        }
    }

    actual fun turnTo(volume: Float) {
        player?.setVolume(volume, volume)
    }

    actual fun stop() {
        player?.release()
        player = null
    }

    // The noises of the games are not media, so they do not count.
    private fun hasMusicOfItsOwn(): Boolean =
        context.getSystemService(AudioManager::class.java)
            .activePlaybackConfigurations
            .any { it.audioAttributes.usage == AudioAttributes.USAGE_MEDIA }
}
