package com.eyther.lumbridge.games.common.data.sound

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioFile
import platform.AVFAudio.AVAudioPCMBuffer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.isOtherAudioPlaying
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.writeToURL

@OptIn(ExperimentalForeignApi::class)
internal actual class MusicPlayer {
    private var playback: LoopPlayback? = null

    init {
        // Lets music play on, and follows the switch at the side of the phone.
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, error = null)
    }

    actual fun play(m4a: ByteArray, length: Int, pace: Float) {
        if (AVAudioSession.sharedInstance().isOtherAudioPlaying()) return
        val loop = readLoop(m4a = m4a, length = length) ?: return
        playback = LoopPlayback(loop = loop, pace = pace).also { it.start() }
    }

    actual fun turnTo(volume: Float, highest: Float) {
        playback?.turnTo(volume = volume, highest = highest)
    }

    actual fun stop() {
        playback?.stop()
        playback = null
    }

    // One round exactly, from behind the silence at the front.
    private fun readLoop(m4a: ByteArray, length: Int): AVAudioPCMBuffer? {
        // It only reads files. Where there is no room for one, the game plays on without a tune.
        val url = NSURL.fileURLWithPath(NSTemporaryDirectory() + "game-music.m4a")
        if (!m4a.toData().writeToURL(url, atomically = true)) return null
        val file = AVAudioFile(forReading = url, error = null)
        file.framePosition = MusicLoop.START.toLong()
        val buffer = AVAudioPCMBuffer(
            pCMFormat = file.processingFormat,
            frameCapacity = length.toUInt(),
        )
        file.readIntoBuffer(buffer, frameCount = length.toUInt(), error = null)
        return if (buffer.frameLength < length.toUInt()) null else buffer
    }
}
