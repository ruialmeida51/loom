package com.eyther.lumbridge.games.common.data.sound

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.generated.resources.Res
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

private const val KEY = "music"
private const val OFF = "off"

// Behind the noises, which say what happened.
private const val VOLUME = 0.35f

// As long as the tunes at the end of a game.
private val Hushed = 6.seconds

class CommonGameMusicDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : GameMusicDataSource {
    private val mutableOn = MutableStateFlow(true)
    private val wanted = MutableStateFlow<GameMusicDomain?>(null)
    private val hushes = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override val on = mutableOn.asStateFlow()

    override suspend fun run() = withContext(dispatcher) {
        mutableOn.value = gameSaveDataSource.load(KEY) != OFF
        val player = MusicPlayer()
        try {
            combine(mutableOn, wanted) { on, music -> if (on) music else null }
                .distinctUntilChanged()
                .collectLatest { music ->
                    player.stop()
                    if (music != null) playOn(player = player, music = music)
                }
        } finally {
            player.stop()
        }
    }

    override suspend fun turn(on: Boolean) {
        mutableOn.value = on
        gameSaveDataSource.save(key = KEY, value = if (on) null else OFF)
    }

    override fun play(music: GameMusicDomain?) {
        wanted.value = music
    }

    override fun hush() {
        hushes.tryEmit(Unit)
    }

    private suspend fun playOn(player: MusicPlayer, music: GameMusicDomain) {
        val name = music.name.lowercase()
        player.play(name = name, m4a = Res.readBytes("files/music/$name.m4a"), volume = VOLUME)
        hushes.collectLatest {
            player.turnTo(volume = 0f)
            delay(Hushed)
            player.turnTo(volume = VOLUME)
        }
    }
}
