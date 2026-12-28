package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.domain.sound.SoundScale
import com.eyther.lumbridge.games.common.generated.resources.Res
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

private const val PER_SECOND = 22_050

// A crowd hitting a crowd would otherwise be one long noise.
private val Apart = 55.milliseconds

class CommonGameSoundsDataSource(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : GameSoundsDataSource {
    private val played = mutableMapOf<GameSoundDomain, TimeSource.Monotonic.ValueTimeMark>()
    private var player: SoundPlayer? = null

    override suspend fun run() = withContext(dispatcher) {
        val current = SoundPlayer()
        player = current
        try {
            for (sound in GameSoundDomain.entries) {
                val file = Res.readBytes("files/sounds/${sound.name.lowercase()}.wav")
                val asRecorded = wavSamples(file)
                for (step in 0..highestStep(sound)) {
                    val samples = SoundScale.raise(samples = asRecorded, step = step)
                    val wav = wavFile(samples = samples, perSecond = PER_SECOND)
                    current.load(name = nameOf(sound = sound, step = step), wav = wav)
                    yield()
                }
            }
            awaitCancellation()
        } finally {
            // Games may have been opened again already, with a player of its own.
            if (player === current) player = null
            current.close()
        }
    }

    override fun play(sound: GameSoundDomain, step: Int, volume: Float) {
        val before = played[sound]
        if (before != null && before.elapsedNow() < Apart) return
        played[sound] = TimeSource.Monotonic.markNow()
        player?.play(
            name = nameOf(sound = sound, step = step.coerceIn(0, highestStep(sound))),
            volume = volume,
        )
    }

    private fun highestStep(sound: GameSoundDomain) =
        if (sound.climbs) SoundScale.steps - 1 else 0

    private fun nameOf(sound: GameSoundDomain, step: Int) = "${sound.name.lowercase()}-$step"
}
