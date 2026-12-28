package com.eyther.lumbridge.games.catrunner.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.CatGame
import com.eyther.lumbridge.games.catrunner.domain.usecase.GetCatSaveUseCase
import com.eyther.lumbridge.games.catrunner.domain.usecase.SaveCatUseCase
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerHostViewModelContract
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "CatRunnerHostViewModel"
private const val NOTICE_MILLIS = 2_600L

// A press goes on from the tale at home, but not the one that was still for the last roof.
private const val WATCHES_FOR = 0.8f

// The numbers need far fewer updates than the board.
private const val PUBLISH_SECONDS = 0.1f

class CatRunnerHostViewModel(
    private val getCatSaveUseCase: GetCatSaveUseCase,
    private val saveCatUseCase: SaveCatUseCase,
    private val logManager: LogManager,
) : CatRunnerHostViewModelContract() {

    private val saveMutex = Mutex()
    private var game: CatGame? = null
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

    override fun onLevel(level: Int) {
        logManager.debug(TAG, "📝 onLevel(level($level))")

        keep { onLevel(level) }
    }

    override fun onStarted() {
        logManager.debug(TAG, "📝 onStarted()")

        val current = game ?: return
        current.onStarted()
        noticeJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                run = current.run,
                outcome = null,
                paused = false,
                taken = null,
            )
        }
        publish()
    }

    override fun advance(seconds: Float): List<EscapeNewsDomain> {
        val current = game ?: return emptyList()
        val run = current.run ?: return emptyList()
        val news = current.advance(seconds)
        if (EscapeNewsDomain.CameHome in news) save()
        if (news.any { it is EscapeNewsDomain.PowerTaken }) tell(run.level.power)
        val isOver = run.phase == RunPhaseDomain.HOME && run.phaseSeconds > run.tale.endsAt
        if (isOver && state.value.outcome == null) showOutcome()
        publishedFor += seconds
        if (publishedFor >= PUBLISH_SECONDS) publish()
        return news
    }

    override fun onPress() {
        logManager.debug(TAG, "📝 onPress()")

        val run = game?.run ?: return
        when {
            state.value.paused -> pause(false)
            run.phase != RunPhaseDomain.HOME -> run.onPress()
            run.phaseSeconds > WATCHES_FOR -> showOutcome()
        }
    }

    override fun onRelease() {
        logManager.debug(TAG, "📝 onRelease()")

        game?.run?.onRelease()
    }

    override fun onSwipeDown() {
        logManager.debug(TAG, "📝 onSwipeDown()")

        game?.run?.onSwipeDown()
    }

    override fun onPaused() {
        logManager.debug(TAG, "📝 onPaused()")

        when (game?.run?.phase) {
            null, RunPhaseDomain.READY, RunPhaseDomain.HOME -> Unit
            else -> pause(true)
        }
    }

    override fun onLeft() {
        logManager.debug(TAG, "📝 onLeft()")

        if (game?.onLeft() == null) return
        publish()
        save()
    }

    override fun onUpgrade(upgrade: UpgradeDomain) {
        logManager.debug(TAG, "📝 onUpgrade(upgrade($upgrade))")

        keep { onUpgrade(upgrade) }
    }

    override fun onRunner(runner: RunnerDomain) {
        logManager.debug(TAG, "📝 onRunner(runner($runner))")

        keep { onRunner(runner) }
    }

    override fun onDisguise(disguise: DisguiseDomain) {
        logManager.debug(TAG, "📝 onDisguise(disguise($disguise))")

        keep { onDisguise(disguise) }
    }

    private fun keep(change: CatGame.() -> Boolean) {
        if (game?.change() != true) return
        publish()
        save()
    }

    private fun showOutcome() {
        mutableState.update { oldState ->
            oldState.copy(
                outcome = game?.outcome,
                taken = null,
            )
        }
        publish()
    }

    private fun pause(paused: Boolean) = mutableState.update { oldState ->
        oldState.copy(
            paused = paused,
        )
    }

    private fun tell(power: PowerDomain) {
        noticeJob?.cancel()
        showTaken(power)
        noticeJob = launch {
            delay(NOTICE_MILLIS)
            showTaken(null)
        }
    }

    private fun showTaken(power: PowerDomain?) = mutableState.update { oldState ->
        oldState.copy(
            taken = power,
        )
    }

    private fun publish() {
        val current = game ?: return
        val run = current.run
        publishedFor = 0f
        mutableState.update { oldState ->
            oldState.copy(
                ready = true,
                progress = current.progress,
                part = run?.let { it.cat.x / it.level.home } ?: oldState.part,
                fish = run?.fish ?: oldState.fish,
                secrets = run?.secrets?.size ?: oldState.secrets,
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
