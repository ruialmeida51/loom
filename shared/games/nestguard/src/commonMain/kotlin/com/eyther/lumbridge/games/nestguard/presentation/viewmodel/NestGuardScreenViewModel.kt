package com.eyther.lumbridge.games.nestguard.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestEffect
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestRunDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import com.eyther.lumbridge.games.nestguard.domain.usecase.GetNestSaveUseCase
import com.eyther.lumbridge.games.nestguard.domain.usecase.SaveNestUseCase
import com.eyther.lumbridge.games.nestguard.presentation.mapper.choiceOn
import com.eyther.lumbridge.games.nestguard.presentation.mapper.toGlance
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestNote
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotChoice
import kotlin.time.Clock
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "NestGuardScreenViewModel"
private const val PUBLISH_SECONDS = 0.12f
private const val NOTE_SECONDS = 5.5f
private const val RESULT_AFTER = 1.4f
private const val FASTEST = 3

class NestGuardScreenViewModel(
    private val getNestSaveUseCase: GetNestSaveUseCase,
    private val saveNestUseCase: SaveNestUseCase,
    private val logManager: LogManager,
) : NestGuardScreenViewModelContract() {

    private val saveMutex = Mutex()
    private var untilPublish = 0f
    private var noteLeft = 0f
    private var overFor = 0f
    private var chosen: Int? = null
    private var bestBefore = 0
    private var scenes: List<StorySceneDomain> = emptyList()
    private val mutableState = MutableStateFlow(NestGuardState())
    private val mutableBattle = MutableStateFlow<NestBattle?>(null)

    override val state = mutableState.asStateFlow()
    override val battle = mutableBattle.asStateFlow()

    private val progress: NestProgressDomain
        get() = state.value.progress ?: NestProgressDomain()

    init {
        launch {
            val saved = getNestSaveUseCase()
            mutableState.update { oldState ->
                oldState.copy(
                    progress = saved,
                )
            }
        }
    }

    override fun advance(seconds: Float): List<NestEffect> {
        val current = battle.value ?: return emptyList()
        if (!state.value.playing) return emptyList()
        // Two pictures to choose from cover the room, so nothing happens behind them.
        val held = state.value.paused || state.value.choice is SpotChoice.PickWay
        if (!held && state.value.scene == null) current.onFrame(seconds * state.value.speed)
        val effects = current.takeEffects()
        for (effect in effects) hear(effect)
        noteLeft -= seconds
        untilPublish -= seconds
        if (untilPublish <= 0) publish()
        if (current.over != null && state.value.result == null) {
            overFor += seconds
            if (overFor >= RESULT_AFTER) finish(current)
        }
        return effects
    }

    override fun onPlay(place: PlaceDomain) {
        logManager.debug(TAG, "📝 onPlay(place($place))")

        begin(place = place, run = null)
    }

    override fun onCarryOn() {
        logManager.debug(TAG, "📝 onCarryOn()")

        val run = progress.run ?: return
        begin(place = run.place, run = run)
    }

    override fun onAgain() {
        logManager.debug(TAG, "📝 onAgain()")

        val current = battle.value ?: return
        begin(place = current.place, run = null)
    }

    override fun onNext() {
        logManager.debug(TAG, "📝 onNext()")

        val level = when (val place = battle.value?.place) {
            is PlaceDomain.Level -> place.level
            is PlaceDomain.Stairs, null -> return
        }
        val next = level.next
        if (next == null) {
            tell(listOfNotNull(level.after))
        } else {
            begin(place = PlaceDomain.Level(next), run = null)
        }
    }

    override fun onLeft() {
        logManager.debug(TAG, "📝 onLeft()")

        if (!state.value.playing) return
        val current = battle.value
        // An end that has not been shown yet still counts.
        if (current != null && current.over == null) change(progress.copy(run = current.kept))
        if (current != null && state.value.result == null) finish(current)
        choose(null)
        stop()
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

    override fun onNextWave() {
        logManager.debug(TAG, "📝 onNextWave()")

        choose(null)
        if (state.value.paused) onPaused(false)
        battle.value?.onNextWave()
        publish()
    }

    override fun onSpeed() {
        logManager.debug(TAG, "📝 onSpeed()")

        mutableState.update { oldState ->
            oldState.copy(
                speed = oldState.speed % FASTEST + 1,
            )
        }
    }

    override fun onPaused(paused: Boolean) {
        logManager.debug(TAG, "📝 onPaused(paused($paused))")

        mutableState.update { oldState ->
            oldState.copy(
                paused = paused,
            )
        }
        publish()
    }

    override fun onBoardTapped(at: BoardSpot) {
        logManager.debug(TAG, "📝 onBoardTapped()")

        val current = battle.value ?: return
        val armed = state.value.armed
        if (armed != null) {
            cast(power = armed, at = at)
            return
        }
        val spot = current.map.spotAt(at)
        if (spot == null) choose(null) else tapSpot(spot)
    }

    override fun onSpotTapped(spot: Int) {
        logManager.debug(TAG, "📝 onSpotTapped(spot($spot))")

        tapSpot(spot)
    }

    override fun onBuild(helper: HelperDomain) {
        logManager.debug(TAG, "📝 onBuild(helper($helper))")

        onChosen { battle, spot -> battle.onBuild(spot = spot, helper = helper) }
    }

    override fun onLevelUp() {
        logManager.debug(TAG, "📝 onLevelUp()")

        onChosen { battle, spot -> battle.onLevelUp(spot) }
    }

    override fun onWay(way: WayDomain) {
        logManager.debug(TAG, "📝 onWay(way($way))")

        onChosen { battle, spot -> battle.onWay(spot = spot, way = way) }
    }

    override fun onSell() {
        logManager.debug(TAG, "📝 onSell()")

        onChosen { battle, spot -> battle.onSell(spot) }
    }

    override fun onPowerTapped(power: PowerDomain) {
        logManager.debug(TAG, "📝 onPowerTapped(power($power))")

        val current = battle.value ?: return
        val aiming = state.value.armed != power && current.charged(power) >= 1f
        choose(null)
        mutableState.update { oldState ->
            oldState.copy(
                armed = if (aiming) power else null,
            )
        }
        publish()
    }

    override fun onPowerDropped(power: PowerDomain, at: BoardSpot) {
        logManager.debug(TAG, "📝 onPowerDropped(power($power))")

        cast(power = power, at = at)
    }

    override fun onPowerAtFront(power: PowerDomain) {
        logManager.debug(TAG, "📝 onPowerAtFront(power($power))")

        val front = battle.value?.foes?.minByOrNull { it.left } ?: return
        cast(power = power, at = front.at)
    }

    override fun onUpgrade(upgrade: UpgradeDomain) {
        logManager.debug(TAG, "📝 onUpgrade(upgrade($upgrade))")

        change(progress.withUpgrade(upgrade))
    }

    override fun onStarsTakenBack() {
        logManager.debug(TAG, "📝 onStarsTakenBack()")

        change(progress.copy(upgrades = emptyMap()))
    }

    private fun begin(place: PlaceDomain, run: NestRunDomain?) {
        val told = progress.told
        chosen = null
        overFor = 0f
        noteLeft = 0f
        bestBefore = progress.bestWaves
        // There is one round at a time.
        change(progress.copy(run = run))
        mutableState.update { oldState ->
            NestGuardState(
                progress = oldState.progress,
                speed = oldState.speed,
                playing = true,
            )
        }
        mutableBattle.value = NestBattle(
            place = place,
            progress = progress,
            dice = Dice(seed = Clock.System.now().epochSeconds.toInt()),
            run = run,
        )
        tell(scenesBefore(place).filter { it !in told })
        if (run == null) joined(place)?.let(::say)
        publish()
    }

    // How the last level ended comes first, for whoever left before hearing it.
    private fun scenesBefore(place: PlaceDomain): List<StorySceneDomain> = when (place) {
        is PlaceDomain.Level -> {
            val last = LevelDomain.entries.getOrNull(place.level.ordinal - 1)
            listOfNotNull(last?.after, place.level.before)
        }
        is PlaceDomain.Stairs ->
            listOfNotNull(LevelDomain.entries.last().after, StorySceneDomain.STAIRS)
    }

    // Said the first time only, while the first wave waits.
    private fun joined(place: PlaceDomain): NestNote? {
        val level = when (place) {
            is PlaceDomain.Level -> place.level
            is PlaceDomain.Stairs -> return null
        }
        val helper = level.helpers.singleOrNull()
        return when {
            level in progress.stars -> null
            helper != null -> NestNote.HelperJoined(helper)
            level.power != null -> NestNote.PowerJoined(level.power)
            else -> null
        }
    }

    private fun tell(scenes: List<StorySceneDomain>) {
        this.scenes = scenes
        mutableState.update { oldState ->
            oldState.copy(
                scene = scenes.firstOrNull(),
                line = 0,
                result = null,
            )
        }
    }

    private fun endScene() {
        val scene = state.value.scene ?: return
        tell(scenes.drop(1))
        change(progress.copy(told = progress.told + scene))
        // The very last scene comes after the last level, with nothing left to play.
        if (scenes.isEmpty() && battle.value?.over != null) stop()
    }

    private fun stop() = mutableState.update { oldState ->
        oldState.copy(
            playing = false,
        )
    }

    private fun hear(effect: NestEffect) {
        when (effect) {
            is NestEffect.Met -> if (effect.dust !in progress.met) {
                say(NestNote.Met(effect.dust))
                change(progress.copy(met = progress.met + effect.dust))
            }
            is NestEffect.WaveCame -> keepRun()
            is NestEffect.Better -> publish()
            else -> Unit
        }
    }

    // A phone may close the game at any time, so what is kept is written down with every wave.
    private fun keepRun() {
        val current = battle.value ?: return
        val best = if (current.place is PlaceDomain.Stairs) current.wavesHeld else 0
        change(
            progress.copy(
                run = current.kept,
                bestWaves = maxOf(progress.bestWaves, best),
            ),
        )
    }

    private fun finish(current: NestBattle) {
        val result = current.over ?: return
        val before = progress
        val after = when (val place = current.place) {
            is PlaceDomain.Level -> if (result.won) {
                before.withWon(level = place.level, stars = result.stars)
            } else {
                before
            }
            is PlaceDomain.Stairs ->
                before.copy(bestWaves = maxOf(before.bestWaves, result.wavesHeld))
        }
        choose(null)
        mutableState.update { oldState ->
            oldState.copy(
                result = result,
                newBest = after.bestWaves > bestBefore,
                armed = null,
            )
        }
        change(after.copy(run = null))
    }

    private fun tapSpot(spot: Int) {
        val current = battle.value ?: return
        if (!current.onWoken(spot)) choose(if (spot == chosen) null else spot)
        publish()
    }

    private fun choose(spot: Int?) {
        chosen = spot
        mutableState.update { oldState ->
            oldState.copy(
                choice = spot?.let { battle.value?.choiceOn(it) },
                armed = null,
            )
        }
    }

    private fun onChosen(action: (battle: NestBattle, spot: Int) -> Boolean) {
        val current = battle.value ?: return
        val spot = chosen ?: return
        if (action(current, spot)) choose(null)
        publish()
    }

    private fun cast(power: PowerDomain, at: BoardSpot) {
        val current = battle.value ?: return
        current.onPower(power = power, at = current.map.onPath(at))
        mutableState.update { oldState ->
            oldState.copy(
                armed = null,
            )
        }
        publish()
    }

    private fun say(note: NestNote) {
        noteLeft = NOTE_SECONDS
        mutableState.update { oldState ->
            oldState.copy(
                note = note,
            )
        }
    }

    // The controls need far fewer updates than the board.
    private fun publish() {
        val current = battle.value ?: return
        untilPublish = PUBLISH_SECONDS
        val glance = current.toGlance()
        val choice = chosen?.let { spot -> current.choiceOn(spot) }
        val note = note(current)
        mutableState.update { oldState ->
            oldState.copy(
                glance = glance,
                choice = choice,
                note = note,
            )
        }
    }

    // What helps right now goes before what was just said.
    private fun note(current: NestBattle): NestNote? {
        val now = state.value
        // Said until one of them has gone some way. After that the star over it is enough.
        val nobodyChose = current.helpers.none { it.way != null }
        val choosing = current.helpers.firstOrNull { helper ->
            nobodyChose && current.canPickWay(helper)
        }
        val waiting = current.wavesCome == 0
        return when {
            current.over != null || now.choice != null -> null
            now.armed != null -> NestNote.Aim(now.armed)
            now.paused -> NestNote.Paused
            noteLeft > 0 -> now.note
            waiting && current.helpers.isEmpty() -> NestNote.Build
            waiting -> NestNote.Start
            choosing != null -> NestNote.PickWay(choosing.helper)
            else -> null
        }
    }

    private fun change(next: NestProgressDomain) {
        if (next == state.value.progress) return
        mutableState.update { oldState ->
            oldState.copy(
                progress = next,
            )
        }
        save()
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun save() {
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock { state.value.progress?.let { saveNestUseCase(it) } }
            }
        }
    }
}
