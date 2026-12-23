package com.eyther.lumbridge.games.common.data.sound

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.Foundation.NSData
import platform.Foundation.NSLock
import platform.Foundation.create

// The same noise twice in a row would otherwise cut itself off.
private const val VOICES = 3

@OptIn(ExperimentalForeignApi::class)
internal actual class SoundPlayer {
    private val lock = NSLock()
    private val files = mutableMapOf<String, NSData>()
    private val voices = mutableMapOf<String, List<AVAudioPlayer>>()

    init {
        // Lets music play on, and follows the switch at the side of the phone.
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, error = null)
    }

    actual fun load(name: String, wav: ByteArray) {
        val file = wav.toData()
        guarded { files[name] = file }
    }

    // Most noises are never heard in one sitting, so their voices are made when they are.
    actual fun play(name: String, volume: Float) = guarded {
        val file = files[name] ?: return@guarded
        val own = voices.getOrPut(name) {
            List(VOICES) { AVAudioPlayer(data = file, error = null) }
        }
        val voice = own.firstOrNull { !it.playing } ?: own.first()
        voice.volume = volume
        voice.currentTime = 0.0
        voice.play()
    }

    actual fun close() = guarded {
        for (voice in voices.values.flatten()) voice.stop()
        voices.clear()
        files.clear()
    }

    private fun guarded(action: () -> Unit) {
        lock.lock()
        try {
            action()
        } finally {
            lock.unlock()
        }
    }

    @OptIn(BetaInteropApi::class)
    private fun ByteArray.toData(): NSData = usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
    }
}
