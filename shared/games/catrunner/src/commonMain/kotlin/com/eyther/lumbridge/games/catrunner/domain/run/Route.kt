package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import kotlin.math.exp

/** Faster with distance, a little less so all the time and never by leaps. */
internal fun speedAt(x: Float): Float {
    val grown = 1 - exp(-x.coerceAtLeast(0f) / RunTuning.SPEED_GROWS_OVER)
    return RunTuning.FIRST_SPEED + (RunTuning.TOP_SPEED - RunTuning.FIRST_SPEED) * grown
}
