package com.eyther.lumbridge.games.hub.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.games.common.domain.usecase.GetMusicOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetSoundOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnSoundUseCase
import com.eyther.lumbridge.games.hub.domain.usecase.GetHighScoresStreamUseCase
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesOverviewHostState
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesOverviewHostViewModelContract
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update

private const val TAG = "GamesOverviewHostViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class GamesOverviewHostViewModel(
    private val getHighScoresStreamUseCase: GetHighScoresStreamUseCase,
    private val getSoundOnStreamUseCase: GetSoundOnStreamUseCase,
    private val turnSoundUseCase: TurnSoundUseCase,
    private val getMusicOnStreamUseCase: GetMusicOnStreamUseCase,
    private val turnMusicUseCase: TurnMusicUseCase,
    private val logManager: LogManager,
) : GamesOverviewHostViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private val mutableState = MutableStateFlow(GamesOverviewHostState())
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
}
