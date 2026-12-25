package com.eyther.lumbridge.games.hub.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.domain.usecase.GetMusicOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetSoundOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.SendBestsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnAllSoundUseCase
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesHostState
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesHostViewModelContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow

private const val TAG = "GamesHostViewModel"

/**
 * What every game needs. It lives for as long as Games is open, whichever game that is, and leaves
 * the Games page to itself: the scores load again when somebody comes back to it.
 */
class GamesHostViewModel(
    private val getSoundOnStreamUseCase: GetSoundOnStreamUseCase,
    private val getMusicOnStreamUseCase: GetMusicOnStreamUseCase,
    private val turnAllSoundUseCase: TurnAllSoundUseCase,
    private val playSoundUseCase: PlaySoundUseCase,
    private val playMusicUseCase: PlayMusicUseCase,
    private val runSoundsUseCase: RunSoundsUseCase,
    private val sendBestsUseCase: SendBestsUseCase,
    private val logManager: LogManager,
) : GamesHostViewModelContract() {
    private val mutableState = MutableStateFlow(GamesHostState())
        .observeWith(viewModelScope) { state ->
            combine(getSoundOnStreamUseCase(), getMusicOnStreamUseCase()) { sound, music ->
                sound || music
            }
                .updateState(state) { heard ->
                    copy(
                        anythingHeard = heard,
                    )
                }
        }
        // Without signal it tries again every minute, which is no use while nobody is looking.
        .observeWith(viewModelScope) { flow<Unit> { sendBestsUseCase() } }

    override val state = mutableState.asStateFlow()

    init {
        launch { runSoundsUseCase() }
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
