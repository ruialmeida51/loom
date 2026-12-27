package com.eyther.lumbridge.games.catrunner.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.domain.run.CatGame
import com.eyther.lumbridge.games.catrunner.domain.usecase.GetCatSaveUseCase
import com.eyther.lumbridge.games.catrunner.domain.usecase.SaveCatUseCase
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerHostViewModelContract
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerState
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.RunNotice
import kotlin.time.Clock
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "CatRunnerHostViewModel"
private const val NOTICE_MILLIS = 2_600L
private const val TUMBLES_FOR = 0.9f
private const val EXPLAINED_RUNS = 2

// The numbers need far fewer updates than the board.
private const val PUBLISH_SECONDS = 0.1f

class CatRunnerHostViewModel(
    private val getCatSaveUseCase: GetCatSaveUseCase,
    private val saveCatUseCase: SaveCatUseCase,
    private val logManager: LogManager,
) : CatRunnerHostViewModelContract() {

    private val saveMutex = Mutex()
    private var game: CatGame? = null
    private var overFor = 0f
    private var publishedFor = 0f
    private var noticeJob: Job? = null
    private val mutableState = MutableStateFlow(CatRunnerState())

    override val state = mutableState.asStateFlow()

    init {
        launch {
            game = CatGame(getCatSaveUseCase())
            publish()
        }
    }

    override fun onStarted() {
        logManager.debug(TAG, "📝 onStarted()")

        val current = game ?: return
        current.onStarted(seed = Clock.System.now().toEpochMilliseconds().toInt())
        overFor = 0f
        mutableState.update { oldState ->
            oldState.copy(
                run = current.run,
                outcome = null,
                paused = false,
                notice = null,
            )
        }
        if (current.progress.runs < EXPLAINED_RUNS) tell(RunNotice.HowTo)
        publish()
    }

    override fun advance(seconds: Float): List<RunNewsDomain> {
        val current = game ?: return emptyList()
        val run = current.run ?: return emptyList()
        if (run.over) {
            overFor += seconds
            if (overFor >= TUMBLES_FOR) showOutcome()
            return emptyList()
        }
        val news = current.advance(seconds)
        for (item in news) {
            if (item is RunNewsDomain.PowerTaken) tell(RunNotice.Power(item.power))
            if (item is RunNewsDomain.MissionDone) tell(RunNotice.MissionDone(item.mission))
        }
        publishedFor += seconds
        if (publishedFor >= PUBLISH_SECONDS || run.over) publish()
        return news
    }

    override fun onPress() {
        logManager.debug(TAG, "📝 onPress()")

        if (state.value.paused) pause(false) else game?.run?.onPress()
    }

    override fun onRelease() {
        logManager.debug(TAG, "📝 onRelease()")

        game?.run?.onRelease()
    }

    override fun onPaused() {
        logManager.debug(TAG, "📝 onPaused()")

        if (game?.run?.over == false) pause(true)
    }

    override fun onLeft() {
        logManager.debug(TAG, "📝 onLeft()")

        if (game?.onEnded() == null) return
        publish()
        save()
    }

    override fun onPlace(place: PlaceDomain) {
        logManager.debug(TAG, "📝 onPlace(place($place))")

        if (game?.onPlace(place) != true) return
        publish()
        save()
    }

    override fun onUpgrade(upgrade: UpgradeDomain) {
        logManager.debug(TAG, "📝 onUpgrade(upgrade($upgrade))")

        if (game?.onUpgrade(upgrade) != true) return
        publish()
        save()
    }

    override fun onRunner(runner: RunnerDomain) {
        logManager.debug(TAG, "📝 onRunner(runner($runner))")

        if (game?.onRunner(runner) != true) return
        publish()
        save()
    }

    override fun onDisguise(disguise: DisguiseDomain) {
        logManager.debug(TAG, "📝 onDisguise(disguise($disguise))")

        if (game?.onDisguise(disguise) != true) return
        publish()
        save()
    }

    private fun showOutcome() {
        val outcome = game?.onEnded() ?: return
        mutableState.update { oldState ->
            oldState.copy(
                outcome = outcome,
                paused = false,
                notice = null,
            )
        }
        publish()
        save()
    }

    private fun pause(paused: Boolean) = mutableState.update { oldState ->
        oldState.copy(
            paused = paused,
        )
    }

    private fun tell(notice: RunNotice) {
        noticeJob?.cancel()
        showNotice(notice)
        noticeJob = launch {
            delay(NOTICE_MILLIS)
            showNotice(null)
        }
    }

    private fun showNotice(notice: RunNotice?) = mutableState.update { oldState ->
        oldState.copy(
            notice = notice,
        )
    }

    private fun publish() {
        val current = game ?: return
        publishedFor = 0f
        mutableState.update { oldState ->
            oldState.copy(
                ready = true,
                progress = current.progress,
                metres = current.run?.counts?.metres ?: oldState.metres,
                points = current.run?.points?.toInt() ?: oldState.points,
                fish = current.run?.counts?.fish ?: oldState.fish,
            )
        }
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun save() {
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock {
                    val current = game ?: return@withLock
                    saveCatUseCase(current.progress)
                }
            }
        }
    }
}
