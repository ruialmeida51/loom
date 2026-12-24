package com.eyther.lumbridge.games.common.presentation.sound

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.eyther.lumbridge.games.common.domain.sound.GameBuzzDomain
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

// Closer together they become one long shake.
private val Apart = 120.milliseconds

/** Shakes the phone a little. */
class GameBuzzer(private val haptics: HapticFeedback) {
    private var last: TimeSource.Monotonic.ValueTimeMark? = null

    fun buzz(buzz: GameBuzzDomain) {
        val before = last
        if (before != null && before.elapsedNow() < Apart) return
        last = TimeSource.Monotonic.markNow()
        haptics.performHapticFeedback(
            when (buzz) {
                GameBuzzDomain.LIGHT -> HapticFeedbackType.SegmentTick
                GameBuzzDomain.STRONG -> HapticFeedbackType.LongPress
                GameBuzzDomain.GOOD -> HapticFeedbackType.Confirm
                GameBuzzDomain.BAD -> HapticFeedbackType.Reject
            },
        )
    }
}
