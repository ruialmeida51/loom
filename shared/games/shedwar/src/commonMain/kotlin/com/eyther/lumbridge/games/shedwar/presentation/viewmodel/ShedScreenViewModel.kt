package com.eyther.lumbridge.games.shedwar.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.viewmodel.lifecycle.launch
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedSide
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShelfDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain
import com.eyther.lumbridge.games.shedwar.domain.model.WarDomain
import com.eyther.lumbridge.games.shedwar.domain.usecase.FinishWarUseCase
import com.eyther.lumbridge.games.shedwar.domain.usecase.GetShedRecordUseCase
import com.eyther.lumbridge.games.shedwar.domain.usecase.SaveShedRecordUseCase
import com.eyther.lumbridge.games.shedwar.domain.usecase.StartWarUseCase
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.FighterOffer
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.ShedScreenViewModelContract
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.ShedState
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.WarGlance
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.WarResult
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "ShedScreenViewModel"
private const val FASTEST = 2
private const val ENDING_SECONDS = 1.8f

// Bars move in steps this small, so that the page is not drawn again on every frame.
private const val STEPS = 40

class ShedScreenViewModel(
    private val getShedRecordUseCase: GetShedRecordUseCase,
    private val saveShedRecordUseCase: SaveShedRecordUseCase,
    private val startWarUseCase: StartWarUseCase,
    private val finishWarUseCase: FinishWarUseCase,
    private val logManager: LogManager,
) : ShedScreenViewModelContract() {

    private val saveMutex = Mutex()
    private var untilOver = ENDING_SECONDS
    private val mutableState = MutableStateFlow(ShedState())
    private val mutableBattle = MutableStateFlow<ShedBattle?>(null)

    override val state = mutableState.asStateFlow()
    override val battle = mutableBattle.asStateFlow()

    init {
        launch {
            val record = getShedRecordUseCase()
            mutableState.update { oldState ->
                oldState.copy(
                    loading = false,
                    record = record,
                )
            }
        }
    }

    override fun advance(seconds: Float) {
        val current = battle.value ?: return
        if (state.value.result != null) return
        if (current.loser == null) {
            current.advance(seconds * state.value.speed)
            publish()
        } else {
            // The shed is seen to fall before anybody says who won.
            untilOver -= seconds
            if (untilOver <= 0) finish(current)
        }
    }

    override fun onFeudStarted(feud: FeudDomain) {
        logManager.debug(TAG, "📝 onFeudStarted(feud($feud))")

        start(WarDomain.NextDoor(feud))
    }

    override fun onStreetStarted() {
        logManager.debug(TAG, "📝 onStreetStarted()")

        start(WarDomain.Street(state.value.record.street ?: StreetDomain()))
    }

    override fun onSent(role: RoleDomain) {
        logManager.debug(TAG, "📝 onSent(role($role))")

        battle.value?.onSent(role)
        publish()
    }

    override fun onShelfBought() {
        logManager.debug(TAG, "📝 onShelfBought()")

        battle.value?.onShelfBought()
        publish()
    }

    override fun onAgedUp() {
        logManager.debug(TAG, "📝 onAgedUp()")

        battle.value?.onAgedUp()
        publish()
    }

    override fun onUnleashed() {
        logManager.debug(TAG, "📝 onUnleashed()")

        battle.value?.onUnleashed()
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

    private fun start(war: WarDomain) {
        untilOver = ENDING_SECONDS
        mutableBattle.value = startWarUseCase(war)
        mutableState.update { oldState ->
            oldState.copy(
                war = war,
                result = null,
            )
        }
        publish()
    }

    private fun finish(battle: ShedBattle) {
        val war = state.value.war ?: return
        mutableState.update { oldState ->
            oldState.copy(
                record = finishWarUseCase(record = oldState.record, war = war, battle = battle),
                result = WarResult(
                    won = battle.loser == SideDomain.NEIGHBOUR,
                    seconds = battle.seconds.toInt(),
                ),
            )
        }
        save()
    }

    private fun publish() {
        val glance = battle.value?.let(::glance) ?: return
        mutableState.update { oldState ->
            oldState.copy(
                glance = glance,
            )
        }
    }

    private fun glance(battle: ShedBattle): WarGlance {
        val you = battle.you
        val shelf = you.nextForShelf()
        return WarGlance(
            coins = you.coins,
            age = you.age,
            agePart = you.experienceNeeded?.let { stepped(you.experience.toFloat() / it) },
            offers = RoleDomain.entries.map { role -> offer(you = you, role = role) },
            shelf = shelf,
            shelfAffordable = when (shelf) {
                is ShelfDomain.Turret -> you.coins >= shelf.cost
                is ShelfDomain.Place -> you.coins >= shelf.cost
                is ShelfDomain.Full -> false
            },
            specialPart = stepped(you.specialPart),
            yourLife = stepped(you.life / you.mostLife),
            hisLife = stepped(battle.neighbour.life / battle.neighbour.mostLife),
            hisAge = battle.neighbour.age,
            yours = you.fighters.size,
            his = battle.neighbour.fighters.size,
        )
    }

    private fun offer(you: ShedSide, role: RoleDomain): FighterOffer {
        val fighter = FighterDomain.of(age = you.age, role = role)
        val cost = you.cost(role)
        val next = you.waiting.firstOrNull() == fighter
        return FighterOffer(
            fighter = fighter,
            cost = cost,
            affordable = you.coins >= cost,
            waiting = you.waiting.count { it == fighter },
            trainedPart = if (next) stepped(you.trainedPart) else 0f,
        )
    }

    // Only a bar that is full looks full, and only an empty one looks empty.
    private fun stepped(part: Float): Float = when {
        part >= 1 -> 1f
        part <= 0 -> 0f
        else -> (part * STEPS).toInt().coerceAtLeast(1) / STEPS.toFloat()
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun save() = launch {
        withContext(NonCancellable) {
            saveMutex.withLock { saveShedRecordUseCase(state.value.record) }
        }
    }
}
