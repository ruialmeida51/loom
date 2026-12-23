package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetGalleryStreamUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPaintingUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPatternUseCase
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

private const val SAMPLE_PATTERN = 1

class GalleryScreenViewModel(
    private val getGalleryStreamUseCase: GetGalleryStreamUseCase,
    private val getPaintingUseCase: GetPaintingUseCase,
    private val keepBestUseCase: KeepBestUseCase,
) : GalleryScreenViewModelContract() {

    private val mutableState = MutableStateFlow(GalleryState())
        .observeWith(viewModelScope) { state ->
            getGalleryStreamUseCase()
                .onEach { gallery ->
                    keepBestUseCase(game = GameDomain.QUIET_COLOURS, best = gallery.finishedCount)
                }
                .updateState(state) { gallery ->
                    copy(
                        gallery = gallery,
                    )
                }
        }
        .observeWith(viewModelScope) { state ->
            flow { emit(getPaintingUseCase(pictureId = GetPatternUseCase.idOf(SAMPLE_PATTERN))) }
                .map { painting -> painting.copy(painted = painting.map.colourable) }
                .updateState(state) { painting ->
                    copy(
                        sample = painting,
                    )
                }
        }

    override val state = mutableState.asStateFlow()
}
