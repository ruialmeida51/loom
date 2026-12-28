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
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.darwin.NSObjectProtocol

/** One tune that goes round until it is stopped. Every one has an engine of its own. */
@OptIn(ExperimentalForeignApi::class)
internal class LoopPlayback(private val loop: AVAudioPCMBuffer, pace: Float) {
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

    fun start() {
        // Other headphones can stop an engine, and nothing but this starts it again.
        changes = NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVAudioEngineConfigurationChangeNotification,
            `object` = engine,
            queue = NSOperationQueue.mainQueue,
        ) { if (changes != null) begin() }
        begin()
    }

    fun turnTo(volume: Float, highest: Float) {
        engine.mainMixerNode.outputVolume = volume
        band.frequency = highest
    }

    fun stop() {
        changes?.let(NSNotificationCenter.defaultCenter::removeObserver)
        changes = null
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
}
