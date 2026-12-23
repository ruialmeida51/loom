package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPaintingsStreamUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPatternPageUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPatternUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.SavePatternPageUseCase
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PatternsScreenViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PatternsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update

private const val TAG = "PatternsScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class PatternsScreenViewModel(
    private val getPatternUseCase: GetPatternUseCase,
    private val getPaintingsStreamUseCase: GetPaintingsStreamUseCase,
    private val getPatternPageUseCase: GetPatternPageUseCase,
    private val savePatternPageUseCase: SavePatternPageUseCase,
    private val logManager: LogManager,
) : PatternsScreenViewModelContract() {

    // Null until it is known which page was open last time.
    private val page = MutableStateFlow<Int?>(null)
    private val mutableState = MutableStateFlow(PatternsState())
        .observeWith(viewModelScope) { state ->
            page
                .filterNotNull()
                .flatMapLatest { page ->
                    val first = page * PAGE_SIZE + 1
                    getPaintingsStreamUseCase(
                        pictures = (first until first + PAGE_SIZE).map(getPatternUseCase::invoke),
                    )
                }
                .updateState(state) { paintings ->
                    copy(
                        paintings = paintings,
                    )
                }
        }

    override val state = mutableState.asStateFlow()

    init {
        launch { show(getPatternPageUseCase()) }
    }

    override fun onNextPage() {
        logManager.debug(TAG, "📝 onNextPage()")

        turnTo(state.value.page + 1)
    }

    override fun onPreviousPage() {
        logManager.debug(TAG, "📝 onPreviousPage()")

        if (state.value.canGoBack) turnTo(state.value.page - 1)
    }

    private fun turnTo(newPage: Int) {
        show(newPage)
        launch { savePatternPageUseCase(page = newPage) }
    }

    private fun show(newPage: Int) {
        mutableState.update { oldState ->
            oldState.copy(
                page = newPage,
                paintings = emptyList(),
            )
        }
        page.value = newPage
    }
}
