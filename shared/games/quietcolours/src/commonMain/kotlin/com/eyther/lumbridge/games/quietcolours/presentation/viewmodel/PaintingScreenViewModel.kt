package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetNextPictureUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPaintingUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.SavePaintingUseCase
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PaintingScreenViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PaintingState
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "PaintingScreenViewModel"

// Long enough to see a colour finish before the next is in hand.
private const val NEXT_NUMBER_MILLIS = 420L
private const val FINISH_MILLIS = 650L

class PaintingScreenViewModel(
    private val params: Params,
    private val getPaintingUseCase: GetPaintingUseCase,
    private val savePaintingUseCase: SavePaintingUseCase,
    private val getNextPictureUseCase: GetNextPictureUseCase,
    private val logManager: LogManager,
) : PaintingScreenViewModelContract() {

    private val saveMutex = Mutex()
    private var nextNumberJob: Job? = null
    private val mutableState = MutableStateFlow(PaintingState())

    override val state = mutableState.asStateFlow()

    init {
        launch {
            val painting = getPaintingUseCase(pictureId = params.pictureId)
            mutableState.update { oldState ->
                oldState.copy(
                    painting = painting,
                    number = painting.nextColour(),
                    finished = painting.finished,
                )
            }
        }
    }

    override fun onNumberSelected(number: Int) {
        logManager.debug(TAG, "📝 onNumberSelected(number($number))")

        nextNumberJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                number = number,
            )
        }
    }

    override fun onPiecePainted(piece: Int) {
        logManager.debug(TAG, "📝 onPiecePainted(piece($piece))")

        val painting = state.value.painting?.paint(piece) ?: return
        show(painting)
        save()
        val number = state.value.number
        if (number == null || number in painting.left) return
        nextNumberJob?.cancel()
        nextNumberJob = launch {
            delay(if (painting.finished) FINISH_MILLIS else NEXT_NUMBER_MILLIS)
            mutableState.update { oldState ->
                oldState.copy(
                    number = painting.nextColour(after = number),
                    finished = painting.finished,
                )
            }
        }
    }

    override fun onStartOver() {
        logManager.debug(TAG, "📝 onStartOver()")

        mutableState.update { oldState ->
            oldState.copy(
                confirmingStartOver = true,
            )
        }
    }

    override fun onStartOverCancelled() {
        logManager.debug(TAG, "📝 onStartOverCancelled()")

        mutableState.update { oldState ->
            oldState.copy(
                confirmingStartOver = false,
            )
        }
    }

    override fun onStartOverConfirmed() {
        logManager.debug(TAG, "📝 onStartOverConfirmed()")

        val empty = state.value.painting?.copy(painted = emptyList()) ?: return
        mutableState.update { oldState ->
            oldState.copy(
                painting = empty,
                number = empty.nextColour(),
                finished = false,
                round = oldState.round + 1,
                confirmingStartOver = false,
            )
        }
        save()
    }

    override fun onNextPicture(onFound: (pictureId: String) -> Unit) {
        logManager.debug(TAG, "📝 onNextPicture()")

        launch { onFound(getNextPictureUseCase(pictureId = params.pictureId)) }
    }

    private fun show(painting: PaintingDomain) =
        mutableState.update { oldState ->
            oldState.copy(
                painting = painting,
            )
        }

    // One at a time and always the latest, and finished even when the screen closes meanwhile.
    private fun save() {
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock {
                    state.value.painting?.let { savePaintingUseCase(painting = it) }
                }
            }
        }
    }
}
