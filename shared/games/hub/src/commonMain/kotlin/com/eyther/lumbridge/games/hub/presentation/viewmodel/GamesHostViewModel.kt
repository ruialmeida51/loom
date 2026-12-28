package com.eyther.lumbridge.games.hub.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import com.eyther.lumbridge.games.common.domain.usecase.ChangeGameVolumesUseCase
import com.eyther.lumbridge.games.common.domain.usecase.ChangeMusicIntensityUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetGameVolumesStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.SendBestsUseCase
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesHostState
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesHostViewModelContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

private const val TAG = "GamesHostViewModel"

/**
 * What every game needs. It lives for as long as Games is open, whichever game that is, and leaves
 * the Games page to itself: the scores load again when somebody comes back to it.
 */
class GamesHostViewModel(
    private val getGameVolumesStreamUseCase: GetGameVolumesStreamUseCase,
    private val changeGameVolumesUseCase: ChangeGameVolumesUseCase,
    private val playSoundUseCase: PlaySoundUseCase,
    private val playMusicUseCase: PlayMusicUseCase,
    private val changeMusicIntensityUseCase: ChangeMusicIntensityUseCase,
    private val runSoundsUseCase: RunSoundsUseCase,
    private val sendBestsUseCase: SendBestsUseCase,
    private val logManager: LogManager,
) : GamesHostViewModelContract() {
    private val mutableState = MutableStateFlow(GamesHostState())
        .observeWith(viewModelScope) { state ->
            getGameVolumesStreamUseCase()
                .updateState(state) { changed ->
                    copy(
                        volumes = changed,
                    )
                }
        }
        // Without signal it tries again every minute, which is no use while nobody is looking.
        .observeWith(viewModelScope) { flow<Unit> { sendBestsUseCase() } }

    override val state = mutableState.asStateFlow()

    init {
        launch { runSoundsUseCase() }
    }

    override fun onVolumesVisibilityChanged(visible: Boolean) {
        logManager.debug(TAG, "📝 onVolumesVisibilityChanged($visible)")

        mutableState.update { oldState ->
            oldState.copy(
                showVolumes = visible,
            )
        }
    }

    override fun onVolumesChanged(volumes: GameVolumesDomain) {
        logManager.debug(TAG, "📝 onVolumesChanged($volumes)")

        launch { changeGameVolumesUseCase(volumes = volumes) }
    }

    override fun onTuneChanged(tune: GameTuneDomain?) {
        logManager.debug(TAG, "📝 onTuneChanged($tune)")

        playMusicUseCase(tune = tune)
    }

    override fun onIntensityChanged(intensity: Float) {
        logManager.debug(TAG, "📝 onIntensityChanged($intensity)")

        changeMusicIntensityUseCase(intensity = intensity)
    }

    override fun play(sound: GameSoundDomain, step: Int, volume: Float) =
        playSoundUseCase(sound = sound, step = step, volume = volume)
}
