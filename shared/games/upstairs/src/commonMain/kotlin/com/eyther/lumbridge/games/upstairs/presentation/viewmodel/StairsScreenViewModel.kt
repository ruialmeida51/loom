package com.eyther.lumbridge.games.upstairs.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.viewmodel.lifecycle.launch
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import com.eyther.lumbridge.games.upstairs.domain.plan
import com.eyther.lumbridge.games.upstairs.domain.usecase.GetStairsSaveUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.SaveStairsUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartClimbUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartDailyClimbUseCase
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.FightGlance
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.FoeGlance
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsScreenViewModelContract
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsState
import kotlin.time.Clock
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

private const val TAG = "StairsScreenViewModel"
private const val CARD_SECONDS = 0.12f
private const val STEP_SECONDS = 0.15f
private const val ENDING_SECONDS = 0.9f

class StairsScreenViewModel(
    private val getStairsSaveUseCase: GetStairsSaveUseCase,
    private val saveStairsUseCase: SaveStairsUseCase,
    private val startClimbUseCase: StartClimbUseCase,
    private val startDailyClimbUseCase: StartDailyClimbUseCase,
    private val logManager: LogManager,
) : StairsScreenViewModelContract() {

    private val saveMutex = Mutex()
    private var stairs: StairsClimb? = null
    private var untilNext = 0f
    private var ending = false
    private val mutableState = MutableStateFlow(StairsState())
    private val mutableFight = MutableStateFlow<StairsFight?>(null)

    override val state = mutableState.asStateFlow()
    override val fight = mutableFight.asStateFlow()

    init {
        launch {
            val save = getStairsSaveUseCase()
            mutableState.update { oldState ->
                oldState.copy(
                    loading = false,
                    record = save.record,
                    saved = save.climb,
                    today = today(),
                )
            }
        }
    }

    // Hits and foes take their turns one by one, slowly enough to follow.
    override fun advance(seconds: Float) {
        val current = fight.value ?: return
        untilNext -= seconds
        if (untilNext > 0) return
        when {
            current.step() -> {
                untilNext = STEP_SECONDS
                publish()
            }
            current.result == null -> Unit
            ending -> {
                ending = false
                change { onFightOver() }
            }
            else -> {
                ending = true
                untilNext = ENDING_SECONDS
            }
        }
    }

    override fun onHeroPicked(hero: HeroDomain) {
        logManager.debug(TAG, "📝 onHeroPicked(hero($hero))")

        if (!state.value.record.has(hero)) return
        keep(state.value.record.copy(hero = hero))
    }

    override fun onCreaks() {
        logManager.debug(TAG, "📝 onCreaks()")

        val record = state.value.record
        val earned = record.wins.coerceAtMost(StairsTuning.CREAKS)
        keep(record.copy(creaks = (record.creaks + 1) % (earned + 1)))
    }

    override fun onClimbStarted() {
        logManager.debug(TAG, "📝 onClimbStarted()")

        climb(startClimbUseCase(state.value.record))
    }

    override fun onDailyClimbStarted() {
        logManager.debug(TAG, "📝 onDailyClimbStarted()")

        climb(startDailyClimbUseCase(record = state.value.record, day = today()))
    }

    override fun onCarriedOn() {
        logManager.debug(TAG, "📝 onCarriedOn()")

        val saved = state.value.saved ?: return
        val page = stairs?.page
        val left = page == null || page is StairsPageDomain.Over || page is StairsPageDomain.Fight
        // A room that was open stays open. A fight starts again from its door.
        if (left) climb(saved) else publish()
    }

    override fun onDoor(lane: Int) {
        logManager.debug(TAG, "📝 onDoor(lane($lane))")

        change { onDoor(lane) }
    }

    override fun onCardPlayed(index: Int, target: FightFoe?) {
        logManager.debug(TAG, "📝 onCardPlayed(index($index))")

        val current = fight.value ?: return
        if (current.onPlayed(index = index, target = target)) untilNext = CARD_SECONDS
        publish()
    }

    override fun onTurnEnded() {
        logManager.debug(TAG, "📝 onTurnEnded()")

        fight.value?.onTurnEnded()
        publish()
    }

    override fun onRewardTaken(card: CardDomain?) {
        logManager.debug(TAG, "📝 onRewardTaken(card($card))")

        change { onRewardTaken(card) }
    }

    override fun onFound(keepsake: KeepsakeDomain) {
        logManager.debug(TAG, "📝 onFound(keepsake($keepsake))")

        change { onFound(keepsake) }
    }

    override fun onChosen(choice: Int) {
        logManager.debug(TAG, "📝 onChosen(choice($choice))")

        change { onChosen(choice) }
    }

    override fun onTeaDrunk() {
        logManager.debug(TAG, "📝 onTeaDrunk()")

        change { onTeaDrunk() }
    }

    override fun onSharpenOpened() {
        logManager.debug(TAG, "📝 onSharpenOpened()")

        change { onSharpenOpened() }
    }

    override fun onLoseCardOpened() {
        logManager.debug(TAG, "📝 onLoseCardOpened()")

        change { onLoseCardOpened() }
    }

    override fun onSharpened(index: Int) {
        logManager.debug(TAG, "📝 onSharpened(index($index))")

        change { onSharpened(index) }
    }

    override fun onCardLost(index: Int) {
        logManager.debug(TAG, "📝 onCardLost(index($index))")

        change { onCardLost(index) }
    }

    override fun onNeverMind() {
        logManager.debug(TAG, "📝 onNeverMind()")

        change { onNeverMind() }
    }

    override fun onBought(index: Int) {
        logManager.debug(TAG, "📝 onBought(index($index))")

        change { onBought(index) }
    }

    override fun onRoomLeft() {
        logManager.debug(TAG, "📝 onRoomLeft()")

        change { onRoomLeft() }
    }

    override fun onKeptGoing() {
        logManager.debug(TAG, "📝 onKeptGoing()")

        change { onKeptGoing() }
    }

    override fun onWentToBed() {
        logManager.debug(TAG, "📝 onWentToBed()")

        change { onWentToBed() }
    }

    private fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

    private fun climb(climb: ClimbDomain) {
        stairs = StairsClimb(record = state.value.record, climb = climb)
        change { }
    }

    private fun change(action: StairsClimb.() -> Unit) {
        val current = stairs ?: return
        current.action()
        untilNext = 0f
        ending = false
        publish()
        save()
    }

    private fun keep(record: StairsRecordDomain) {
        mutableState.update { oldState ->
            oldState.copy(
                record = record,
            )
        }
        save()
    }

    private fun publish() {
        val current = stairs ?: return
        val over = current.page is StairsPageDomain.Over
        val glance = current.fight?.let(::glance)
        mutableFight.value = current.fight
        mutableState.update { oldState ->
            oldState.copy(
                record = current.record,
                saved = if (over) null else current.doorstep,
                climb = current.climb,
                page = current.page,
                unlocked = current.unlocked,
                glance = glance,
                today = today(),
            )
        }
    }

    private fun glance(fight: StairsFight) = FightGlance(
        life = fight.life,
        block = fight.block,
        steam = fight.steam,
        multiplier = fight.multiplier,
        cards = fight.cards,
        playable = fight.cards.indices.filter { fight.cost(fight.cards[it]) <= fight.steam },
        foes = fight.standing.map { foe ->
            FoeGlance(foe = foe.foe, life = foe.life, plan = fight.plan(foe))
        },
    )

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun save() = launch {
        withContext(NonCancellable) {
            saveMutex.withLock {
                val current = state.value
                saveStairsUseCase(StairsSaveDomain(record = current.record, climb = current.saved))
            }
        }
    }
}
