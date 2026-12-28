package com.eyther.lumbridge.games.upstairs.presentation.viewmodel

import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.viewmodel.lifecycle.launch
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.bestPick
import com.eyther.lumbridge.games.upstairs.domain.climb.glance
import com.eyther.lumbridge.games.upstairs.domain.climb.handInOrder
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.usecase.GetStairsSaveUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.SaveStairsUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartClimbUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartDailyClimbUseCase
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.FLYING_SECONDS
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.HELD_SECONDS
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsHostViewModelContract
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsState
import kotlin.math.pow
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "StairsHostViewModel"
private const val FIRST_STEP_SECONDS = 0.36f
private const val SHORTEST_STEP_SECONDS = 0.09f
private const val FASTER = 0.92f
private const val QUICK = 0.45f
private const val LARGE_STEP_SECONDS = 0.2f
private const val LANDING_SECONDS = 0.13f
private const val TOTAL_SECONDS = 0.65f
private const val HIT_SECONDS = 1.3f
private const val BEATEN_SECONDS = 1.9f

class StairsHostViewModel(
    private val getStairsSaveUseCase: GetStairsSaveUseCase,
    private val saveStairsUseCase: SaveStairsUseCase,
    private val startClimbUseCase: StartClimbUseCase,
    private val startDailyClimbUseCase: StartDailyClimbUseCase,
    private val logManager: LogManager,
) : StairsHostViewModelContract() {

    private val saveMutex = Mutex()
    private var stairs: StairsClimb? = null
    private var untilNext = 0f
    private val mutableState = MutableStateFlow(StairsState())

    override val state = mutableState.asStateFlow()

    init {
        launch {
            val save = getStairsSaveUseCase()
            val today = today()
            val hero = startDailyClimbUseCase.heroOf(today)
            mutableState.update { oldState ->
                oldState.copy(
                    loading = false,
                    record = save.record,
                    saved = save.climb,
                    today = today,
                    todaysHero = hero,
                )
            }
        }
    }

    override fun advance(seconds: Float) {
        val counting = state.value.counting ?: return
        untilNext -= seconds
        if (untilNext > 0) return
        val next = counting.next()
        if (next == null) publish() else show(next)
    }

    override fun onHeroPicked(hero: HeroDomain) {
        logManager.debug(TAG, "📝 onHeroPicked(hero($hero))")

        val record = state.value.record
        if (record.has(hero)) keep(record.copy(hero = hero))
    }

    override fun onTroublePicked(trouble: TroubleDomain) {
        logManager.debug(TAG, "📝 onTroublePicked(trouble($trouble))")

        val record = state.value.record
        if (trouble <= record.mostTrouble(record.hero)) keep(record.copy(trouble = trouble))
    }

    override fun onQuickChanged(quick: Boolean) {
        logManager.debug(TAG, "📝 onQuickChanged(quick($quick))")

        keep(state.value.record.copy(quick = quick))
    }

    override fun onSorted() {
        logManager.debug(TAG, "📝 onSorted()")

        val record = state.value.record
        keep(record.copy(bySuit = !record.bySuit))
    }

    override fun onClimbStarted() {
        logManager.debug(TAG, "📝 onClimbStarted()")

        climb(startClimbUseCase(state.value.record))
    }

    override fun onDailyClimbStarted() {
        logManager.debug(TAG, "📝 onDailyClimbStarted()")

        climb(startDailyClimbUseCase(today()))
    }

    override fun onCarriedOn() {
        logManager.debug(TAG, "📝 onCarriedOn()")

        state.value.saved?.let(::climb)
    }

    override fun onLeft() {
        logManager.debug(TAG, "📝 onLeft()")

        if (state.value.counting != null) publish()
    }

    override fun onCardPicked(id: Int) {
        logManager.debug(TAG, "📝 onCardPicked(id($id))")

        val climb = state.value.climb ?: return
        val picked = state.value.picked
        val full = picked.size == StairsTuning.MOST_PICKED
        if (state.value.counting != null || id !in climb.hand || full && id !in picked) return
        pick(if (id in picked) picked - id else picked + id)
    }

    override fun onPlayed() {
        logManager.debug(TAG, "📝 onPlayed()")

        val climb = stairs ?: return
        if (state.value.counting != null) return
        val counted = climb.onPlayed(pickedInOrder()) ?: return
        save(climb)
        untilNext = 0f
        show(
            CountingGlance(
                counted = counted,
                isBeaten = climb.climb.page is StairsPageDomain.Paid,
                pace = if (state.value.record.quick) QUICK else 1f,
            ),
        )
    }

    override fun onSwapped() {
        logManager.debug(TAG, "📝 onSwapped()")

        val picked = pickedInOrder()
        change { onSwapped(picked) }
    }

    // The first tap shows what it comes to, and the next one goes on.
    override fun onCountingSkipped() {
        logManager.debug(TAG, "📝 onCountingSkipped()")

        val counting = state.value.counting ?: return
        if (counting.isTotalled) {
            publish()
        } else {
            show(counting.totalled())
        }
    }

    override fun onTreatUsed(treat: TreatDomain) {
        logManager.debug(TAG, "📝 onTreatUsed(treat($treat))")

        val picked = pickedInOrder()
        change { onTreatUsed(treat = treat, picked = picked) }
    }

    override fun onCollected() {
        logManager.debug(TAG, "📝 onCollected()")

        change { onCollected() }
    }

    override fun onCharmBought(offer: CharmOfferDomain) {
        logManager.debug(TAG, "📝 onCharmBought(charm(${offer.charm}))")

        change { onCharmBought(offer) }
    }

    override fun onTreatBought(treat: TreatDomain) {
        logManager.debug(TAG, "📝 onTreatBought(treat($treat))")

        change { onTreatBought(treat) }
    }

    override fun onPractised(kind: HandKindDomain) {
        logManager.debug(TAG, "📝 onPractised(kind($kind))")

        change { onPractised(kind) }
    }

    override fun onLookedAgain() {
        logManager.debug(TAG, "📝 onLookedAgain()")

        change { onLookedAgain() }
    }

    override fun onCharmSold(charm: CharmDomain) {
        logManager.debug(TAG, "📝 onCharmSold(charm($charm))")

        change { onCharmSold(charm) }
    }

    override fun onCharmMoved(charm: CharmDomain, places: Int) {
        logManager.debug(TAG, "📝 onCharmMoved(charm($charm), places($places))")

        change { onCharmMoved(charm = charm, places = places) }
    }

    override fun onStarted() {
        logManager.debug(TAG, "📝 onStarted()")

        change { onStarted() }
    }

    override fun onComplained() {
        logManager.debug(TAG, "📝 onComplained()")

        change { onComplained() }
    }

    override fun onParcelBought(parcel: ParcelDomain) {
        logManager.debug(TAG, "📝 onParcelBought(kind(${parcel.kind}))")

        change { onParcelBought(parcel) }
    }

    override fun onAlterationBought(alteration: AlterationDomain) {
        logManager.debug(TAG, "📝 onAlterationBought(alteration($alteration))")

        change { onAlterationBought(alteration) }
    }

    override fun onItemKept(item: ParcelItemDomain) {
        logManager.debug(TAG, "📝 onItemKept()")

        val picked = pickedInOrder()
        change { onItemKept(item = item, picked = picked) }
    }

    override fun onParcelLeft() {
        logManager.debug(TAG, "📝 onParcelLeft()")

        change { onParcelLeft() }
    }

    override fun onSneaked() {
        logManager.debug(TAG, "📝 onSneaked()")

        change { onSneaked() }
    }

    override fun onWentUp() {
        logManager.debug(TAG, "📝 onWentUp()")

        change { onWentUp() }
    }

    override fun onKeptGoing() {
        logManager.debug(TAG, "📝 onKeptGoing()")

        change { onKeptGoing() }
    }

    override fun onWentToBed() {
        logManager.debug(TAG, "📝 onWentToBed()")

        change { onWentToBed() }
    }

    private fun climb(climb: ClimbDomain) {
        stairs = StairsClimb(record = state.value.record, climb = climb)
        change { }
    }

    private fun change(action: StairsClimb.() -> Unit) {
        val climb = stairs ?: return
        if (state.value.counting != null) return
        climb.action()
        publish()
        save(climb)
    }

    private fun keep(settings: StairsRecordDomain) {
        mutableState.update { oldState ->
            oldState.copy(
                record = settings,
            )
        }
        val current = stairs
        if (current == null) {
            save(StairsSaveDomain(record = settings, climb = state.value.saved))
        } else {
            current.onSettings(settings)
            save(current)
        }
    }

    private fun pickedInOrder(): List<Int> {
        val climb = state.value.climb ?: return emptyList()
        return climb.handInOrder(state.value.record.bySuit)
            .map { it.id }
            .filter { it in state.value.picked }
    }

    private fun pick(picked: Set<Int>) {
        val climb = state.value.climb
        val playing = climb?.page is StairsPageDomain.Playing
        val glance = if (playing) climb?.glance(picked.toList()) else null
        mutableState.update { oldState ->
            oldState.copy(
                picked = picked,
                glance = glance,
            )
        }
    }

    // Each step comes a little sooner than the one before, so that a long hand picks up speed. What
    // kind of hand it is and whatever multiplies get a moment of their own.
    private fun stepSeconds(counting: CountingGlance): Float {
        val step = (FIRST_STEP_SECONDS * FASTER.pow(counting.shown))
            .coerceAtLeast(SHORTEST_STEP_SECONDS)
        val isLarge = counting.shown == 1 || (counting.step?.gain?.times ?: WHOLE) > WHOLE
        return if (isLarge) step + LARGE_STEP_SECONDS else step
    }

    private fun show(counting: CountingGlance) {
        untilNext = counting.pace * when (counting.beat) {
            CountingBeat.LANDING -> LANDING_SECONDS
            CountingBeat.COUNTING -> stepSeconds(counting)
            CountingBeat.HELD -> HELD_SECONDS
            CountingBeat.TOTALLED -> TOTAL_SECONDS
            CountingBeat.FLYING -> FLYING_SECONDS
            CountingBeat.HIT -> if (counting.isBeaten) BEATEN_SECONDS else HIT_SECONDS
        }
        mutableState.update { oldState ->
            oldState.copy(
                counting = counting,
                picked = emptySet(),
                glance = null,
                suggested = emptySet(),
            )
        }
    }

    private fun publish() {
        val current = stairs ?: return
        val climb = current.climb
        val over = climb.page is StairsPageDomain.Over
        val playing = climb.page is StairsPageDomain.Playing
        val isFirst = StairsHintDomain.PICK !in current.record.hints
        val suggested = if (playing && isFirst) climb.bestPick().toSet() else emptySet()
        val today = today()
        val hero = startDailyClimbUseCase.heroOf(today)
        mutableState.update { oldState ->
            oldState.copy(
                record = current.record,
                saved = if (over) null else climb,
                climb = climb,
                picked = emptySet(),
                glance = null,
                suggested = suggested,
                counting = null,
                unlocked = current.unlocked,
                today = today,
                todaysHero = hero,
            )
        }
    }

    private fun save(current: StairsClimb) {
        val over = current.climb.page is StairsPageDomain.Over
        save(
            StairsSaveDomain(
                record = current.record,
                climb = if (over) null else current.climb,
            ),
        )
    }

    // One at a time and in order, and finished even when the page closes meanwhile.
    private fun save(save: StairsSaveDomain) = launch {
        withContext(NonCancellable) {
            saveMutex.withLock { saveStairsUseCase(save) }
        }
    }
}
