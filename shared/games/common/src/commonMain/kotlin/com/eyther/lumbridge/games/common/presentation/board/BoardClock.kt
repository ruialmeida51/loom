package com.eyther.lumbridge.games.common.presentation.board

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds

private val Frame = 1.seconds / 60
private val LongestFrame = 50.milliseconds
private val ShortestDisplayFrame = 4.milliseconds

/**
 * Picks the frames of the display on which a board moves: sixty a second however fast the screen
 * is, and fewer when the scene can wait. All times are those of the display's frames.
 */
internal class BoardClock {
    private var moved = Duration.ZERO
    private var due = Duration.ZERO
    private var seen: Duration? = null
    private var displayFrame = Frame
    // How long the next move counts for, when that is not the time that went by.
    private var length: Duration? = Frame

    /**
     * @return how many milliseconds the board moves on at the frame [at], or null when it is not
     *   due yet.
     */
    fun onFrame(at: Duration): Int? {
        seen?.let { before ->
            displayFrame = (at - before).coerceIn(ShortestDisplayFrame, Frame)
        }
        seen = at
        if (at < due - displayFrame / 2) return null
        // From whole moments, or a little time would get lost on every frame.
        val sinceLast = (at.inWholeMilliseconds - moved.inWholeMilliseconds)
            .coerceAtMost(LongestFrame.inWholeMilliseconds)
        val passed = length?.inWholeMilliseconds ?: sinceLast
        length = null
        // Late by a whole frame, it starts a new beat instead of hurrying after the old one.
        if (at - due > Frame) due = at
        moved = at
        return passed.toInt()
    }

    /**
     * Plans the move after this one, for a scene that can wait [rest].
     *
     * @return how long nothing needs to be drawn, or zero to ask for the very next frame.
     */
    fun plan(rest: Duration): Duration {
        due += rest.coerceAtLeast(Frame)
        val spare = due - moved - displayFrame / 2
        if (spare <= displayFrame) return Duration.ZERO
        seen = null
        return spare
    }

    /** Something happened, so the board moves as soon as it may. */
    fun hurry() {
        due = minOf(due, moved + Frame)
    }

    /**
     * The board stood still for a while.
     *
     * @param length all of it when the scene slept as long as it asked to, or null when something
     *   woke it. It then begins with one short frame, so that nothing jumps.
     */
    fun onRested(length: Duration?) {
        this.length = length ?: Frame
        due = moved + Frame
        seen = null
    }

    companion object {
        // A scene that can wait longer than this is asleep, not just slow.
        val LongestPace: Duration = LongestFrame

        fun frameTime(nanos: Long): Duration = nanos.nanoseconds
    }
}
