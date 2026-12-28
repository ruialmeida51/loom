package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import com.eyther.lumbridge.games.common.domain.sound.EASY_INTENSITY
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import com.eyther.lumbridge.games.common.generated.resources.Res
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// As long as the tunes at the end of a game.
private val HushedFor = 6.seconds
private val BetweenSteps = 50.milliseconds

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

    // Outlives a tune: a game often ends on a page that has another one.
    private val hushed = MutableStateFlow(false)

    override suspend fun run() = withContext(dispatcher) {
        hushed.value = false
        launch { runHushes() }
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

    override fun changeIntensity(intensity: Float) {
        this.intensity.value = intensity.coerceIn(0f, 1f)
    }

    override fun hush() {
        hushes.tryEmit(Unit)
    }

    private suspend fun runHushes() {
        hushes.collectLatest {
            hushed.value = true
            delay(HushedFor)
            hushed.value = false
        }
    }

    private suspend fun playOn(player: MusicPlayer, tune: GameTuneDomain) {
        val name = tune.music.name.lowercase()
        player.play(
            m4a = Res.readBytes("files/music/$name.m4a"),
            length = MusicLoop.lengthOf(tune.music),
            pace = tune.pace,
        )
        // It is out here so that a new target goes on from wherever the last one had got to.
        var mood = MusicMood(volume = 0f, intensity = intensity.value)
        combine(gameVolumesDataSource.volumes, intensity, hushed) { volumes, intensity, isHushed ->
            MusicMood.of(volumes = volumes, intensity = intensity, hushed = isHushed)
        }
            .collectLatest { target ->
                do {
                    mood = mood.towards(target)
                    player.turnTo(volume = mood.volume, highest = mood.highest)
                    delay(BetweenSteps)
                } while (mood != target)
            }
    }
}
