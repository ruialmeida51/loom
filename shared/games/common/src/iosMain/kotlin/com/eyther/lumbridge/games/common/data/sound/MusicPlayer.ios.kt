package com.eyther.lumbridge.games.common.data.sound

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioFile
import platform.AVFAudio.AVAudioPCMBuffer
import platform.AVFAudio.AVAudioPlayerNode
import platform.AVFAudio.AVAudioPlayerNodeBufferLoops
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.AVAudioUnitEQ
import platform.AVFAudio.AVAudioUnitEQFilterParameters
import platform.AVFAudio.AVAudioUnitEQFilterTypeLowPass
import platform.AVFAudio.AVAudioUnitVarispeed
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.writeToURL

@OptIn(ExperimentalForeignApi::class)
internal actual class MusicPlayer {
    private var engine: AVAudioEngine? = null
    private val filter = AVAudioUnitEQ(numberOfBands = 1u)
    private val band = filter.bands.first() as AVAudioUnitEQFilterParameters

    init {
        // Lets music play on, and follows the switch at the side of the phone.
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, error = null)
        band.filterType = AVAudioUnitEQFilterTypeLowPass
        band.bypass = false
    }

    actual fun play(m4a: ByteArray, length: Int, pace: Float) {
        if (AVAudioSession.sharedInstance().isOtherAudioPlaying()) return
        val loop = readLoop(m4a = m4a, length = length)
        if (loop.frameLength < length.toUInt()) return
        val next = AVAudioEngine()
        val player = AVAudioPlayerNode()
        val speed = AVAudioUnitVarispeed().apply { rate = pace }
        for (node in listOf(player, speed, filter)) next.attachNode(node)
        next.connect(player, to = speed, format = loop.format)
        next.connect(speed, to = filter, format = loop.format)
        next.connect(filter, to = next.mainMixerNode, format = loop.format)
        next.mainMixerNode.outputVolume = 0f
        player.scheduleBuffer(
            loop,
            atTime = null,
            options = AVAudioPlayerNodeBufferLoops,
            completionHandler = null,
        )
        if (!next.startAndReturnError(null)) return
        player.play()
        engine = next
    }

    actual fun turnTo(volume: Float, highest: Float) {
        engine?.mainMixerNode?.outputVolume = volume
        band.frequency = highest
    }

    actual fun stop() {
        engine?.run {
            stop()
            detachNode(filter)
        }
        engine = null
    }

    // One round exactly, from behind the silence at the front.
    private fun readLoop(m4a: ByteArray, length: Int): AVAudioPCMBuffer {
        // It only reads files.
        val url = NSURL.fileURLWithPath(NSTemporaryDirectory() + "game-music.m4a")
        m4a.toData().writeToURL(url, atomically = true)
        val file = AVAudioFile(forReading = url, error = null)
        file.framePosition = MusicLoop.START.toLong()
        val buffer = AVAudioPCMBuffer(
            pCMFormat = file.processingFormat,
            frameCapacity = length.toUInt(),
        )
        file.readIntoBuffer(buffer, frameCount = length.toUInt(), error = null)
        return buffer
    }
}
