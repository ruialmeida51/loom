package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import com.eyther.lumbridge.games.common.domain.sound.EASY_INTENSITY
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import com.eyther.lumbridge.games.common.generated.resources.Res
import kotlin.math.abs
import kotlin.math.pow
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Behind the noises, which say what happened.
private const val LOUDEST = 0.55f

// A calm moment is quieter, and only its low notes are heard: as if it played next door.
private const val CALM_VOLUME = 0.7f
private const val CALM_HIGHEST = 900f
private const val OPEN_HIGHEST = 14_000f

// As long as the tunes at the end of a game.
private val Hushed = 6.seconds

// It grows into a new mood instead of jumping there.
private val Apart = 50.milliseconds
private const val STEP = 0.04f

class CommonGameMusicDataSource(
    private val gameVolumesDataSource: GameVolumesDataSource,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : GameMusicDataSource {
    private val wanted = MutableStateFlow<GameTuneDomain?>(null)
    private val intensity = MutableStateFlow(EASY_INTENSITY)
    private val hushes = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override suspend fun run() = withContext(dispatcher) {
        val player = MusicPlayer()
        try {
            combine(gameVolumesDataSource.volumes, wanted) { volumes, tune ->
                if (volumes.musicHeard > 0) tune else null
            }
                .distinctUntilChanged()
                .collectLatest { tune ->
                    player.stop()
                    if (tune != null) playOn(player = player, tune = tune)
                }
        } finally {
            player.stop()
        }
    }

    override fun play(tune: GameTuneDomain?) {
        wanted.value = tune
    }

    override fun feel(intensity: Float) {
        this.intensity.value = intensity.coerceIn(0f, 1f)
    }

    override fun hush() {
        hushes.tryEmit(Unit)
    }

    private suspend fun playOn(player: MusicPlayer, tune: GameTuneDomain) = coroutineScope {
        val name = tune.music.name.lowercase()
        player.play(
            m4a = Res.readBytes("files/music/$name.m4a"),
            length = MusicLoop.lengthOf(tune.music),
            pace = tune.pace,
        )
        val hushed = MutableStateFlow(false)
        launch {
            hushes.collectLatest {
                hushed.value = true
                delay(Hushed)
                hushed.value = false
            }
        }
        var volume = 0f
        var mood = intensity.value
        combine(gameVolumesDataSource.volumes, intensity, hushed) { volumes, feels, quiet ->
            val loud = CALM_VOLUME + (1 - CALM_VOLUME) * feels
            val aim = if (quiet) 0f else volumes.musicHeard * loud * LOUDEST
            aim to feels
        }
            .collectLatest { (loudness, feels) ->
                do {
                    volume = volume.towards(loudness)
                    mood = mood.towards(feels)
                    player.turnTo(volume = volume, highest = highestAt(mood))
                    delay(Apart)
                } while (volume != loudness || mood != feels)
            }
    }

    // Ears hear pitch in steps that multiply.
    private fun highestAt(mood: Float): Float =
        CALM_HIGHEST * (OPEN_HIGHEST / CALM_HIGHEST).pow(mood)

    private fun Float.towards(aim: Float): Float =
        if (abs(aim - this) <= STEP) aim else this + if (aim > this) STEP else -STEP
}
