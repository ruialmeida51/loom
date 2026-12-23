package com.eyther.lumbridge.games.tidyup.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.tidyup.domain.cupboard.TidyGame
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyNewsDomain
import com.eyther.lumbridge.games.tidyup.domain.usecase.GetTidySaveUseCase
import com.eyther.lumbridge.games.tidyup.domain.usecase.SaveTidyUseCase
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyNotice
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpScreenViewModelContract
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpState
import kotlin.time.Clock
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "TidyUpScreenViewModel"
private const val NOTICE_MILLIS = 3_000L

class TidyUpScreenViewModel(
    private val getTidySaveUseCase: GetTidySaveUseCase,
    private val saveTidyUseCase: SaveTidyUseCase,
    private val logManager: LogManager,
) : TidyUpScreenViewModelContract() {

    private val saveMutex = Mutex()
    private var game: TidyGame? = null
    private var unseen = emptyList<TidyNewsDomain>()
    private var bramHelped = 0
    private var noticeJob: Job? = null
    private val mutableState = MutableStateFlow(TidyUpState())

    override val state = mutableState.asStateFlow()

    init {
        launch {
            game = TidyGame(getTidySaveUseCase())
            publish()
        }
    }

    override fun takeNews(): List<TidyNewsDomain> = unseen.also { unseen = emptyList() }

    override fun onOpened(wall: Boolean) {
        logManager.debug(TAG, "📝 onOpened(wall($wall))")

        open(wall)
        if (game?.progress?.nextCupboard == 1) tell(TidyNotice.HowTo)
    }

    override fun onMessedUp() {
        logManager.debug(TAG, "📝 onMessedUp()")

        val current = game ?: return
        unseen = emptyList()
        current.onMessedUp(newSeed())
        showComparison(false)
        publish()
        save()
    }

    override fun onMove(move: TidyMoveDomain) {
        logManager.debug(TAG, "📝 onMove(move($move))")

        change { onMove(move) }
    }

    override fun onFindTaken() {
        logManager.debug(TAG, "📝 onFindTaken()")

        change { onFindTaken() }
    }

    override fun onAskedBram() {
        logManager.debug(TAG, "📝 onAskedBram()")

        if (change { onAskedBram() }) tell(TidyNotice.BramHelped(bramHelped++))
    }

    override fun onShut() {
        logManager.debug(TAG, "📝 onShut()")

        if (state.value.onWall) open(wall = true) else showComparison(true)
    }

    private fun open(wall: Boolean) {
        val current = game ?: return
        unseen = emptyList()
        current.onOpened(wall = wall, seed = newSeed())
        noticeJob?.cancel()
        showNotice(null)
        showComparison(false)
        publish()
        save()
    }

    private fun newSeed(): Int = Clock.System.now().toEpochMilliseconds().toInt()

    private fun change(move: TidyGame.() -> Boolean): Boolean {
        val current = game ?: return false
        if (!current.move()) return false
        val news = current.takeNews()
        unseen = unseen + news
        for (item in news) if (item is TidyNewsDomain.Found) tell(TidyNotice.Found(item.find))
        publish()
        save()
        return true
    }

    private fun showComparison(comparing: Boolean) = mutableState.update { oldState ->
        oldState.copy(
            comparing = comparing,
        )
    }

    private fun tell(notice: TidyNotice) {
        noticeJob?.cancel()
        showNotice(notice)
        noticeJob = launch {
            delay(NOTICE_MILLIS)
            showNotice(null)
        }
    }

    private fun showNotice(notice: TidyNotice?) = mutableState.update { oldState ->
        oldState.copy(
            notice = notice,
        )
    }

    private fun publish() {
        val current = game ?: return
        mutableState.update { oldState ->
            oldState.copy(
                ready = true,
                progress = current.progress,
                cupboard = current.cupboard,
                onWall = current.onWall,
            )
        }
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun save() {
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock {
                    val current = game ?: return@withLock
                    saveTidyUseCase(current.progress)
                }
            }
        }
    }
}
