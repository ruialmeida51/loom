package com.eyther.lumbridge.games.common.data.sound

import android.media.AudioAttributes
import android.media.AudioManager
import com.eyther.lumbridge.core.data.local.PlatformStorage
import java.io.IOException

internal actual class MusicPlayer {
    private var playback: LoopPlayback? = null

    actual fun play(m4a: ByteArray, length: Int, pace: Float) {
        if (hasMusicOfItsOwn()) return
        val samples = try {
            decodeMusic(m4a)
        } catch (_: IOException) {
            // A phone that cannot read it plays on without the tune.
            return
        }
        if (samples.size < MusicLoop.START + length) return
        val mixer = LoopMixer(samples = samples, length = length, pace = pace)
        playback = try {
            LoopPlayback(mixer).also { it.start() }
        } catch (_: UnsupportedOperationException) {
            // The phone has no track left to give, so there is no tune either.
            null
        }
    }

    actual fun turnTo(volume: Float, highest: Float) {
        playback?.turnTo(volume = volume, highest = highest)
    }

    actual fun stop() {
        playback?.stop()
        playback = null
    }

    // The noises of the games are not media, so they do not count.
    private fun hasMusicOfItsOwn(): Boolean =
        PlatformStorage.applicationContext.getSystemService(AudioManager::class.java)
            .activePlaybackConfigurations
            .any { it.audioAttributes.usage == AudioAttributes.USAGE_MEDIA }
}
