package com.eyther.lumbridge.games.buttonbox.presentation.viewmodel

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMoveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDrawers
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxPlay
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxStep
import com.eyther.lumbridge.games.buttonbox.domain.usecase.GetBoxSaveUseCase
import com.eyther.lumbridge.games.buttonbox.domain.usecase.SaveBoxUseCase
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.BoxDone
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.ButtonBoxHostViewModelContract
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.ButtonBoxState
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

private const val TAG = "ButtonBoxHostViewModel"

class ButtonBoxHostViewModel(
    private val getBoxSaveUseCase: GetBoxSaveUseCase,
    private val saveBoxUseCase: SaveBoxUseCase,
    private val logManager: LogManager,
) : ButtonBoxHostViewModelContract() {

    private val saveMutex = Mutex()
    private val loaded = CompletableDeferred<Unit>()
    private var save = BoxSaveDomain()
    private var current: BoxRoundDomain? = null
    private var done: BoxDone? = null
    private val mutableState = MutableStateFlow(ButtonBoxState())

    override val state = mutableState.asStateFlow()

    private val luck: Int get() = Clock.System.now().toEpochMilliseconds().toInt()

    init {
        launch {
            save = getBoxSaveUseCase()
            loaded.complete(Unit)
            mutableState.update { oldState ->
                oldState.copy(
                    save = save,
                )
            }
        }
    }

    override fun onBoardOpened(bottomless: Boolean) {
        logManager.debug(TAG, "📝 onBoardOpened(bottomless($bottomless))")

        launch {
            loaded.await()
            val finished = current
            if (!bottomless && done != null && finished != null) {
                // A page that is built again still shows how the drawer went.
                lay(round = finished, done = done)
                return@launch
            }
            lay(
                if (bottomless) {
                    save.bottomless ?: BoxDrawers.openBottomless(luck)
                } else {
                    save.round ?: BoxDrawers.open(number = save.drawer, luck = luck)
                },
            )
        }
    }

    override fun onBoxShown() {
        logManager.debug(TAG, "📝 onBoxShown()")

        done = null
    }

    override fun onSameDrawer() {
        logManager.debug(TAG, "📝 onSameDrawer()")

        val number = state.value.done?.drawer ?: return
        lay(BoxDrawers.open(number = number, luck = luck))
    }

    override fun onNextDrawer() {
        logManager.debug(TAG, "📝 onNextDrawer()")

        lay(BoxDrawers.open(number = save.drawer, luck = luck))
    }

    override fun onTryAgain() {
        logManager.debug(TAG, "📝 onTryAgain()")

        val number = current?.drawer?.number ?: return
        if (state.value.ranOut) lay(BoxDrawers.open(number = number, luck = luck))
    }

    override fun play(move: BoxMoveDomain): List<BoxStep> {
        val before = current ?: return emptyList()
        if (before.finished || before.ranOut) return emptyList()
        val steps = BoxPlay(before).play(move)
        val after = steps.lastOrNull()?.round ?: return emptyList()
        if (after == before) return steps
        val known = save.keepsakes.size
        val piecesBefore = save.shop.size
        current = after
        save = save.after(after)
        val drawer = after.drawer
        if (after.finished && drawer != null) {
            done = BoxDone(
                drawer = drawer.number,
                spools = after.spools,
                swaps = after.swaps,
                keepsake = save.keepsakes.getOrNull(known),
                restored = save.shop.getOrNull(piecesBefore),
            )
        }
        keep()
        return steps
    }

    override fun show(round: BoxRoundDomain, resting: Boolean) {
        mutableState.update { oldState ->
            oldState.copy(
                save = save,
                round = round,
                ranOut = resting && round.ranOut,
                done = if (resting) done else null,
            )
        }
    }

    private fun lay(round: BoxRoundDomain, done: BoxDone? = null) {
        current = round
        this.done = done
        mutableState.update { oldState ->
            oldState.copy(
                save = save,
                round = round,
                deal = oldState.deal + 1,
                ranOut = false,
                done = done,
            )
        }
    }

    // One at a time and always the latest, and finished even when the page closes meanwhile.
    private fun keep() {
        launch {
            withContext(NonCancellable) {
                saveMutex.withLock { saveBoxUseCase(save) }
            }
        }
    }
}
