package com.eyther.lumbridge.games.common.presentation.board

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val Frame = 1.seconds / 60
private val LongestFrame = 50.milliseconds
private val ShortestDisplayFrame = 4.milliseconds

// Screens are never exactly as fast as they say.
private const val NEARLY = 0.1

/**
 * Picks the frames of the display on which a board moves: at least sixty a second, always the same
 * number of the screen's own frames apart, and fewer when the scene can wait. Sixty on a screen of
 * ninety would show one frame for twice as long as the next, and that is seen as stuttering. All
 * times are those of the display's frames.
 */
internal class BoardClock {
    private var moved = Duration.ZERO
    private var due = Duration.ZERO
    private var seen: Duration? = null
    private var displayFrame = Frame
    // How long the next move counts for, when that is not the time that went by.
    private var length: Duration? = Frame

    // As many whole frames of this screen as fit in a sixtieth of a second. One frame says little
    // about how fast a screen is, so whatever is close to sixty a second counts as that.
    private val pace: Duration
        get() {
            if (displayFrame > Frame * (1 - NEARLY)) return Frame
            return displayFrame * (Frame / displayFrame + NEARLY).toInt()
        }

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
        due += rest.coerceAtLeast(pace)
        val spare = due - moved - displayFrame / 2
        if (spare <= displayFrame) return Duration.ZERO
        seen = null
        return spare
    }

    /** Something happened, so the board moves as soon as it may. */
    fun hurry() {
        due = minOf(due, moved + pace)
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
    }
}
