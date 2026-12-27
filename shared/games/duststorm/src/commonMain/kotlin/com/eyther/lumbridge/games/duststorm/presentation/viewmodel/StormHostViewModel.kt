package com.eyther.lumbridge.games.duststorm.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage
import com.eyther.lumbridge.games.duststorm.domain.night.StormWalker
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import com.eyther.lumbridge.games.duststorm.domain.usecase.GetStormSaveUseCase
import com.eyther.lumbridge.games.duststorm.domain.usecase.SaveStormUseCase
import com.eyther.lumbridge.games.duststorm.domain.usecase.StartNightUseCase
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormBossHealth
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormEnd
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormHostViewModelContract
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormState
import kotlin.time.Clock
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "StormHostViewModel"
private const val SHOWN_EVERY = 0.15f
private const val KEPT_EVERY = 5f
private const val NEWS_LASTS = 3.2f

class StormHostViewModel(
    private val getStormSaveUseCase: GetStormSaveUseCase,
    private val saveStormUseCase: SaveStormUseCase,
    private val startNightUseCase: StartNightUseCase,
    private val logManager: LogManager,
) : StormHostViewModelContract() {
    private val saveMutex = Mutex()
    private val loaded = CompletableDeferred<Unit>()
    private var save = StormSaveDomain()
    private var night: StormNight? = null
    private var shownFor = 0f
    private var keptFor = 0f
    private var newsFor = 0f
    private val mutableState = MutableStateFlow(StormState())
    override val state = mutableState.asStateFlow()

    init {
        launch {
            save = getStormSaveUseCase()
            loaded.complete(Unit)
            showSave()
        }
    }

    override fun onHero(hero: StormHeroDomain) {
        logManager.debug(TAG, "📝 onHero(hero($hero))")

        if (save.has(hero)) change(save.copy(hero = hero))
    }

    override fun onRoom(room: StormRoomDomain) {
        logManager.debug(TAG, "📝 onRoom(room($room))")

        if (save.has(room)) change(save.copy(room = room))
    }

    override fun onWild(wild: Boolean) {
        logManager.debug(TAG, "📝 onWild(wild($wild))")

        change(save.copy(wild = wild))
    }

    override fun onBright(bright: Boolean) {
        logManager.debug(TAG, "📝 onBright(bright($bright))")

        change(save.copy(bright = bright))
    }

    override fun onWalksAlone(walksAlone: Boolean) {
        logManager.debug(TAG, "📝 onWalksAlone(walksAlone($walksAlone))")

        change(save.copy(walksAlone = walksAlone))
    }

    override fun onUpgrade(upgrade: StormUpgradeDomain) {
        logManager.debug(TAG, "📝 onUpgrade(upgrade($upgrade))")

        change(save.bought(upgrade))
    }

    override fun onUpgradesTakenBack() {
        logManager.debug(TAG, "📝 onUpgradesTakenBack()")

        change(save.takenBack())
    }

    override fun onNightOpened() {
        logManager.debug(TAG, "📝 onNightOpened()")

        launch {
            loaded.await()
            if (night == null) begin(save.night ?: startNightUseCase(save))
        }
    }

    override fun onNewNight() {
        logManager.debug(TAG, "📝 onNewNight()")

        save.night?.let { left -> save = save.after(left) }
        begin(startNightUseCase(save))
    }

    override fun onPaused(paused: Boolean) {
        logManager.debug(TAG, "📝 onPaused(paused($paused))")

        if (paused) keepNight()
        mutableState.update { oldState ->
            oldState.copy(
                paused = paused,
            )
        }
    }

    override fun onNightHidden(leaving: Boolean) {
        logManager.debug(TAG, "📝 onNightHidden(leaving($leaving))")

        keepNight()
        if (!leaving) return
        night = null
        mutableState.value = StormState(save = save)
    }

    override fun onIdea(idea: StormIdeaDomain) {
        logManager.debug(TAG, "📝 onIdea(idea($idea))")

        changeNight { onIdea(idea) }
    }

    override fun onPick(pick: StormPickDomain) {
        logManager.debug(TAG, "📝 onPick(pick($pick))")

        changeNight { onPick(pick) }
    }

    override fun onSwapPicks() {
        logManager.debug(TAG, "📝 onSwapPicks()")

        changeNight { onSwapPicks() }
    }

    override fun onRefuse(pick: StormPickDomain) {
        logManager.debug(TAG, "📝 onRefuse(pick($pick))")

        changeNight { onRefuse(pick) }
    }

    override fun onSkipPicks() {
        logManager.debug(TAG, "📝 onSkipPicks()")

        changeNight { onSkip() }
    }

    override fun onChestClosed() {
        logManager.debug(TAG, "📝 onChestClosed()")

        changeNight { walkOn() }
    }

    override fun onNoDawn() {
        logManager.debug(TAG, "📝 onNoDawn()")

        changeNight { onNoDawn() }
    }

    override fun onBed() {
        logManager.debug(TAG, "📝 onBed()")

        changeNight { onEnded() }
    }

    override fun advance(seconds: Float, way: StormWay?) {
        val night = night ?: return
        if (night.page != StormPage.Walking) return
        val walked = way ?: if (save.walksAlone) StormWalker.way(night) else StormWay.Still
        night.onFrame(seconds = seconds, way = walked)
        shownFor += seconds
        keptFor += seconds
        newsFor += seconds
        if (night.page != StormPage.Walking || shownFor > SHOWN_EVERY) showNight(night)
        if (keptFor > KEPT_EVERY) keepNight()
    }

    private fun begin(start: StormNightDomain) {
        val next = StormNight(
            start = start,
            upgrades = save.upgrades,
            weapons = StormWeaponDomain.entries.filter(save::has),
            hasIdeas = save.has(StormFindDomain.IDEAS),
            dice = Dice(seed = Clock.System.now().toEpochMilliseconds().toInt()),
        )
        night = next
        mutableState.value = StormState(save = save, night = next, tonight = start)
        keepNight()
    }

    private fun changeNight(change: StormNight.() -> Unit) {
        val night = night ?: return
        night.change()
        showNight(night)
    }

    private fun showNight(night: StormNight) {
        shownFor = 0f
        val latest = night.takeNews().lastOrNull()
        if (latest != null) newsFor = 0f
        val end = if (night.page == StormPage.Over) state.value.end ?: end(night) else null
        val boss = night.foes.firstOrNull { it.boss != null }
        mutableState.update { oldState ->
            oldState.copy(
                save = save,
                tonight = night.progress,
                page = night.page,
                combo = night.combo,
                boss = boss?.boss?.let { StormBossHealth(it, boss.life / boss.mostLife) },
                news = if (newsFor > NEWS_LASTS) null else latest ?: oldState.news,
                end = end,
            )
        }
    }

    private fun end(night: StormNight): StormEnd {
        val before = save
        save = before.after(night.progress)
        keep()
        return StormEnd(
            buttons = StormTuning.pay(night.progress),
            record = night.progress.seconds > before.longest,
            found = StormFindDomain.entries.filter { save.has(it) && !before.has(it) },
        )
    }

    private fun change(next: StormSaveDomain) {
        save = next
        showSave()
        keep()
    }

    private fun showSave() = mutableState.update { oldState ->
        oldState.copy(
            save = save,
        )
    }

    private fun keepNight() {
        val night = night ?: return
        if (night.page == StormPage.Over) return
        keptFor = 0f
        save = save.copy(night = night.kept())
        showSave()
        keep()
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun keep() {
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock { saveStormUseCase(save) }
            }
        }
    }
}
