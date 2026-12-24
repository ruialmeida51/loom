package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import com.pandulapeter.kubriko.helpers.ManualTickSource
import kotlin.time.Duration
import kotlin.time.TimeSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Asks the display for the frames that [scene] needs, and for none while it rests. A frame the
 * engine is not asked for costs nothing: not only the board but the whole window stays as it is.
 */
internal class BoardLoop(private val ticks: ManualTickSource, private val scene: () -> GameScene) {
    private var touches by mutableIntStateOf(0)

    /** A finger did something, which the board shows on the next frame. */
    fun onTouched() {
        touches++
    }

    /** Draws once more, for what changed just before the board was held still. */
    fun drawOnce() = ticks.tick(1)

    suspend fun play(): Nothing {
        val clock = BoardClock()
        var drawnAt = TimeSource.Monotonic.markNow()
        var moved = false
        // Kept, so that not every frame makes one.
        val onFrame: (Long) -> Unit = { nanos ->
            val passed = clock.onFrame(BoardClock.frameTime(nanos))
            if (passed != null) {
                moved = true
                drawnAt = TimeSource.Monotonic.markNow()
                ticks.tick(passed)
            }
        }
        while (true) {
            moved = false
            while (!moved) withFrameNanos(onFrame)
            rest(clock = clock, drawnAt = drawnAt)
        }
    }

    private suspend fun rest(clock: BoardClock, drawnAt: TimeSource.Monotonic.ValueTimeMark) {
        val rest = scene().restsFor
        if (rest > BoardClock.LongestPace) {
            clock.onRested(length = if (isWokenWithin(rest)) null else rest)
            return
        }
        val spare = clock.plan(rest) - drawnAt.elapsedNow()
        when {
            !spare.isPositive() -> Unit
            rest == Duration.ZERO -> delay(spare)
            isWokenWithin(spare) -> clock.hurry()
        }
    }

    // Whatever the scene looked at to know that it can rest wakes it by changing. Both sides start
    // at once, so nothing can change unseen, and both use the clock that tests turn by hand.
    private suspend fun isWokenWithin(time: Duration): Boolean = coroutineScope {
        val woken = CompletableDeferred<Boolean>()
        launch(start = CoroutineStart.UNDISPATCHED) {
            changes().first()
            woken.complete(true)
        }
        launch(start = CoroutineStart.UNDISPATCHED) {
            delay(time)
            woken.complete(false)
        }
        woken.await().also { coroutineContext.cancelChildren() }
    }

    private fun changes(): Flow<Any> = snapshotFlow {
        touches
        scene().restsFor
        Any()
    }
        .drop(1)
}
