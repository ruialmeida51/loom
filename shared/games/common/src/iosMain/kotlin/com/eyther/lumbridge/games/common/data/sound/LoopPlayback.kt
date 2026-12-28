package com.eyther.lumbridge.games.common.data.sound

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioEngineConfigurationChangeNotification
import platform.AVFAudio.AVAudioPCMBuffer
import platform.AVFAudio.AVAudioPlayerNode
import platform.AVFAudio.AVAudioPlayerNodeBufferLoops
import platform.AVFAudio.AVAudioUnitEQ
import platform.AVFAudio.AVAudioUnitEQFilterParameters
import platform.AVFAudio.AVAudioUnitEQFilterTypeLowPass
import platform.AVFAudio.AVAudioUnitVarispeed
import platform.Foundation.NSLock
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.darwin.NSObjectProtocol

/** One tune that goes round until it is stopped. Every one has an engine of its own. */
@OptIn(ExperimentalForeignApi::class)
internal class LoopPlayback(private val loop: AVAudioPCMBuffer, pace: Float) {
    // The phone tells of other headphones on a thread of its own.
    private val lock = NSLock()
    private val engine = AVAudioEngine()
    private val player = AVAudioPlayerNode()
    private val speed = AVAudioUnitVarispeed().apply { rate = pace }
    private val filter = AVAudioUnitEQ(numberOfBands = 1u)
    private val band = filter.bands.first() as AVAudioUnitEQFilterParameters
    private var changes: NSObjectProtocol? = null

    init {
        band.filterType = AVAudioUnitEQFilterTypeLowPass
        band.bypass = false
        for (node in listOf(player, speed, filter)) engine.attachNode(node)
        engine.connect(player, to = speed, format = loop.format)
        engine.connect(speed, to = filter, format = loop.format)
        engine.connect(filter, to = engine.mainMixerNode, format = loop.format)
        engine.mainMixerNode.outputVolume = 0f
    }

    fun start() = guarded {
        // Other headphones can stop an engine, and nothing but this starts it again.
        changes = NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVAudioEngineConfigurationChangeNotification,
            `object` = engine,
            queue = NSOperationQueue.mainQueue,
        ) { guarded { if (changes != null && !engine.running) begin() } }
        begin()
    }

    fun turnTo(volume: Float, highest: Float) {
        engine.mainMixerNode.outputVolume = volume
        band.frequency = highest
    }

    fun stop() {
        guarded {
            changes?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
            changes = null
        }
        // Not under the lock: the engine may wait for a notification that waits for the lock.
        engine.stop()
    }

    private fun begin() {
        player.stop()
        player.scheduleBuffer(
            loop,
            atTime = null,
            options = AVAudioPlayerNodeBufferLoops,
            completionHandler = null,
        )
        if (engine.startAndReturnError(null)) player.play()
    }

    private fun guarded(action: () -> Unit) {
        lock.lock()
        try {
            action()
        } finally {
            lock.unlock()
        }
    }
}
