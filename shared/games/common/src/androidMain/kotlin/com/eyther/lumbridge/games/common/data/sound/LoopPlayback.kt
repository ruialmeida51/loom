package com.eyther.lumbridge.games.common.data.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread

// A tenth of a second at a time, so that a change of mood is heard at once.
private const val CHUNK = MusicLoop.PER_SECOND / 10
private const val CHUNKS_AHEAD = 3
private const val SAMPLE_BYTES = 2

/** Sends one tune to the loudspeaker on a thread of its own, until [stop]. */
internal class LoopPlayback(private val mixer: LoopMixer) {
    @Volatile private var volume = 0f
    @Volatile private var highest = 0f
    @Volatile private var stopped = false
    private val track = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setSampleRate(MusicLoop.PER_SECOND)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build(),
        )
        .setBufferSizeInBytes(CHUNK * CHUNKS_AHEAD * SAMPLE_BYTES)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()

    fun start() {
        thread(name = "game-music") {
            val output = ShortArray(CHUNK)
            track.play()
            while (!stopped) {
                mixer.fill(output = output, volume = volume, highest = highest)
                // Waits until there is room. A loudspeaker that is gone says so with an error.
                if (track.write(output, 0, output.size) < 0) break
            }
            track.release()
        }
    }

    fun turnTo(volume: Float, highest: Float) {
        this.volume = volume
        this.highest = highest
    }

    // The thread gives the loudspeaker back itself, a few chunks later at most.
    fun stop() {
        volume = 0f
        stopped = true
    }
}
