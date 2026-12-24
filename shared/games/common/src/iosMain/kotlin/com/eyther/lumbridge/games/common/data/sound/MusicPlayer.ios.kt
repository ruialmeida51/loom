package com.eyther.lumbridge.games.common.data.sound

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.isOtherAudioPlaying

private const val FOR_EVER = -1L

@OptIn(ExperimentalForeignApi::class)
internal actual class MusicPlayer {
    private var player: AVAudioPlayer? = null

    init {
        // Lets music play on, and follows the switch at the side of the phone.
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, error = null)
    }

    actual fun play(name: String, m4a: ByteArray, volume: Float) {
        if (AVAudioSession.sharedInstance().isOtherAudioPlaying()) return
        val next = AVAudioPlayer(data = m4a.toData(), error = null)
        next.numberOfLoops = FOR_EVER
        next.volume = volume
        next.play()
        player = next
    }

    actual fun turnTo(volume: Float) {
        player?.volume = volume
    }

    actual fun stop() {
        player?.stop()
        player = null
    }
}
