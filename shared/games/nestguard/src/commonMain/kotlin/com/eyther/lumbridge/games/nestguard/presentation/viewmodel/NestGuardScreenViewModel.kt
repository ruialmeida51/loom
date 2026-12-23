package com.eyther.lumbridge.games.nestguard.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestGoals
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestSaveDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import com.eyther.lumbridge.games.nestguard.domain.usecase.GetAwayUseCase
import com.eyther.lumbridge.games.nestguard.domain.usecase.GetNestSaveUseCase
import com.eyther.lumbridge.games.nestguard.domain.usecase.SaveNestUseCase
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestNotice
import kotlin.time.Clock
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "NestGuardScreenViewModel"
private const val LONGEST_STEP = 0.034f
private const val PUBLISH_SECONDS = 0.13f
private const val SAVE_SECONDS = 5f
private const val NOTICE_SECONDS = 3.6f
private const val FASTEST = 3

class NestGuardScreenViewModel(
    private val getNestSaveUseCase: GetNestSaveUseCase,
    private val saveNestUseCase: SaveNestUseCase,
    private val getAwayUseCase: GetAwayUseCase,
    private val logManager: LogManager,
) : NestGuardScreenViewModelContract() {

    private val saveMutex = Mutex()
    private var earnedUntil = Clock.System.now()
    private var untilPublish = 0f
    private var untilSave = SAVE_SECONDS
    private var noticeLeft = 0f
    private val mutableState = MutableStateFlow(NestGuardState())
    private val mutableBattle = MutableStateFlow<NestBattle?>(null)

    override val state = mutableState.asStateFlow()
    override val battle = mutableBattle.asStateFlow()

    init {
        launch {
            val save = getNestSaveUseCase()
            earnedUntil = save.earnedUntil
            mutableBattle.value = NestBattle(
                progress = save.progress,
                dice = Dice(seed = Clock.System.now().epochSeconds.toInt()),
            )
            publish()
            lookBack()
        }
    }

    override fun advance(seconds: Float) {
        val current = battle.value ?: return
        lookBack()
        if (state.value.away != null) return
        var left = seconds * state.value.speed
        while (left > 0) {
            current.onFrame(left.coerceAtMost(LONGEST_STEP))
            left -= LONGEST_STEP
        }
        current.takeNews().lastOrNull()?.let { news -> tell(NestNotice.News(news)) }
        noticeLeft -= seconds
        if (noticeLeft <= 0) hideNotice()
        untilPublish -= seconds
        if (untilPublish <= 0) publish()
        earnedUntil = Clock.System.now()
        untilSave -= seconds
        if (untilSave <= 0) save()
    }

    override fun onShown() {
        logManager.debug(TAG, "📝 onShown()")

        lookBack()
    }

    override fun onHidden() {
        logManager.debug(TAG, "📝 onHidden()")

        save()
    }

    override fun onAwayCollected() {
        logManager.debug(TAG, "📝 onAwayCollected()")

        val away = state.value.away ?: return
        earnedUntil = Clock.System.now()
        mutableState.update { oldState ->
            oldState.copy(
                away = null,
            )
        }
        tell(NestNotice.CollectedAlone(away.buttons))
        change { onButtonsFound(away.buttons) }
    }

    override fun onStoryTapped(lines: Int) {
        logManager.debug(TAG, "📝 onStoryTapped()")

        if (state.value.line + 1 >= lines) {
            endScene()
            return
        }
        mutableState.update { oldState ->
            oldState.copy(
                line = oldState.line + 1,
            )
        }
    }

    override fun onStorySkipped() {
        logManager.debug(TAG, "📝 onStorySkipped()")

        endScene()
    }

    override fun onBigMove(hero: HeroDomain) {
        logManager.debug(TAG, "📝 onBigMove(hero($hero))")

        val current = battle.value ?: return
        if (!current.onBigMove(hero)) tell(NestNotice.MoveCharging(hero))
        publish()
    }

    override fun onLevelUp(hero: HeroDomain) {
        logManager.debug(TAG, "📝 onLevelUp(hero($hero))")

        val current = battle.value ?: return
        if (!current.onLevelUp(hero)) {
            val missing = current.rules.levelCost(hero) - current.progress.buttons
            tell(NestNotice.NotEnoughButtons(hero = hero, missing = missing))
        }
        publish()
    }

    override fun onHeroMoved(hero: HeroDomain, spot: SpotDomain) {
        logManager.debug(TAG, "📝 onHeroMoved(hero($hero))")

        val current = battle.value ?: return
        if (!current.onMoved(hero = hero, spot = spot)) tell(NestNotice.StandBesideThePath)
        publish()
    }

    override fun onHelper(helper: HelperDomain) {
        logManager.debug(TAG, "📝 onHelper(helper($helper))")

        mutableState.update { oldState ->
            oldState.copy(
                offerLater = false,
            )
        }
        change { onHelper(helper) }
    }

    override fun onHelperLater(later: Boolean) {
        logManager.debug(TAG, "📝 onHelperLater(later($later))")

        mutableState.update { oldState ->
            oldState.copy(
                offerLater = later,
            )
        }
    }

    override fun onMended(fix: HouseFixDomain) {
        logManager.debug(TAG, "📝 onMended(fix($fix))")

        change { onMended(fix) }
    }

    override fun onTwist(twist: TwistDomain) {
        logManager.debug(TAG, "📝 onTwist(twist($twist))")

        mutableState.update { oldState ->
            oldState.copy(
                twist = twist,
            )
        }
    }

    override fun onSpringClean() {
        logManager.debug(TAG, "📝 onSpringClean()")

        change { onSpringClean(state.value.twist) }
    }

    override fun onClimb(climbing: Boolean) {
        logManager.debug(TAG, "📝 onClimb(climbing($climbing))")

        change { onClimb(climbing) }
    }

    override fun onTrick(trick: TrickDomain) {
        logManager.debug(TAG, "📝 onTrick(trick($trick))")

        change { onTrick(trick) }
    }

    override fun onGear(hero: HeroDomain, gear: GearDomain) {
        logManager.debug(TAG, "📝 onGear(hero($hero), gear($gear))")

        change { onGear(hero = hero, gear = gear) }
    }

    override fun onSpeed() {
        logManager.debug(TAG, "📝 onSpeed()")

        mutableState.update { oldState ->
            oldState.copy(
                speed = oldState.speed % FASTEST + 1,
            )
        }
    }

    private fun lookBack() {
        val current = battle.value ?: return
        val save = NestSaveDomain(progress = current.progress, earnedUntil = earnedUntil)
        val away = getAwayUseCase(save = save, now = Clock.System.now()) ?: return
        mutableState.update { oldState ->
            oldState.copy(
                away = away,
            )
        }
    }

    private fun endScene() {
        mutableState.update { oldState ->
            oldState.copy(
                line = 0,
            )
        }
        change { onSceneOver() }
    }

    private fun change(action: NestBattle.() -> Unit) {
        val current = battle.value ?: return
        current.action()
        publish()
        save()
    }

    private fun tell(notice: NestNotice) {
        noticeLeft = NOTICE_SECONDS
        mutableState.update { oldState ->
            oldState.copy(
                notice = notice,
            )
        }
    }

    private fun hideNotice() {
        if (state.value.notice == null) return
        mutableState.update { oldState ->
            oldState.copy(
                notice = null,
            )
        }
    }

    // The pages need far fewer updates than the board.
    private fun publish() {
        val current = battle.value ?: return
        untilPublish = PUBLISH_SECONDS
        val charges = current.progress.team.associateWith { hero ->
            current.charged(hero).coerceAtMost(1f)
        }
        val goal = NestGoals.next(progress = current.progress, rules = current.rules)
        mutableState.update { oldState ->
            oldState.copy(
                progress = current.progress,
                rules = current.rules,
                charges = charges,
                goal = goal,
            )
        }
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun save() {
        untilSave = SAVE_SECONDS
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock {
                    val current = battle.value ?: return@withLock
                    saveNestUseCase(
                        NestSaveDomain(progress = current.progress, earnedUntil = earnedUntil),
                    )
                }
            }
        }
    }
}
