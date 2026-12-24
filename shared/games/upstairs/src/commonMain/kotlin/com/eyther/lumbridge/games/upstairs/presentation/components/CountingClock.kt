package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos

private const val NANOS = 1_000_000_000f
private const val LONGEST_FRAME = 0.1f

/** Lets time pass for a hand that is being counted, and for nothing else. */
@Composable
internal fun CountingClock(running: Boolean, onAdvance: (seconds: Float) -> Unit) {
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var before = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            onAdvance(((now - before) / NANOS).coerceAtMost(LONGEST_FRAME))
            before = now
        }
    }
}
