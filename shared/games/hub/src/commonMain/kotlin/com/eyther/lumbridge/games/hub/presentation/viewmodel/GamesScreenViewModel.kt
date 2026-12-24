package com.eyther.lumbridge.games.hub.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.domain.usecase.GetMusicOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetSoundOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.SendBestsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnAllSoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnSoundUseCase
import com.eyther.lumbridge.games.hub.domain.usecase.GetHighScoresStreamUseCase
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesScreenViewModelContract
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update

private const val TAG = "GamesScreenViewModel"

/** Lives for as long as Games is open, whichever game that is. */
@OptIn(ExperimentalCoroutinesApi::class)
class GamesScreenViewModel(
    private val getHighScoresStreamUseCase: GetHighScoresStreamUseCase,
    private val getSoundOnStreamUseCase: GetSoundOnStreamUseCase,
    private val turnSoundUseCase: TurnSoundUseCase,
    private val playSoundUseCase: PlaySoundUseCase,
    private val getMusicOnStreamUseCase: GetMusicOnStreamUseCase,
    private val turnMusicUseCase: TurnMusicUseCase,
    private val turnAllSoundUseCase: TurnAllSoundUseCase,
    private val playMusicUseCase: PlayMusicUseCase,
    private val runSoundsUseCase: RunSoundsUseCase,
    private val sendBestsUseCase: SendBestsUseCase,
    private val logManager: LogManager,
) : GamesScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private val mutableState = MutableStateFlow(GamesState())
        .observeWith(viewModelScope) { state ->
            getSoundOnStreamUseCase()
                .updateState(state) { on ->
                    copy(
                        soundOn = on,
                    )
                }
        }
        .observeWith(viewModelScope) { state ->
            getMusicOnStreamUseCase()
                .updateState(state) { on ->
                    copy(
                        musicOn = on,
                    )
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getHighScoresStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                highScores = result.value,
                                loading = false,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toTextResource(),
                            )
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    init {
        launch { runSoundsUseCase() }
        launch { sendBestsUseCase() }
    }

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
            )
        }
        refreshRequests.update { it + 1 }
    }

    override fun onSoundTurned() {
        logManager.debug(TAG, "📝 onSoundTurned()")

        launch { turnSoundUseCase(on = !state.value.soundOn) }
    }

    override fun onMusicTurned() {
        logManager.debug(TAG, "📝 onMusicTurned()")

        launch { turnMusicUseCase(on = !state.value.musicOn) }
    }

    override fun onAllSoundTurned() {
        logManager.debug(TAG, "📝 onAllSoundTurned()")

        launch { turnAllSoundUseCase() }
    }

    override fun onMusicChanged(music: GameMusicDomain?) {
        logManager.debug(TAG, "📝 onMusicChanged($music)")

        playMusicUseCase(music = music)
    }

    override fun play(sound: GameSoundDomain, step: Int, volume: Float) =
        playSoundUseCase(sound = sound, step = step, volume = volume)
}
