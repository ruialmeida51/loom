package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.PlaceTuning
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.StretchDomain
import kotlin.math.exp

/** Where on the way a point is. */
internal fun stretchAt(x: Float): StretchDomain {
    val index = (x.coerceAtLeast(0f) / PlaceTuning.LENGTH).toInt()
    val start = index * PlaceTuning.LENGTH
    val end = start + PlaceTuning.LENGTH
    return StretchDomain(
        index = index,
        place = PlaceDomain.entries[index % PlaceDomain.entries.size],
        lap = index / PlaceDomain.entries.size,
        start = start,
        chaseFrom = end - PlaceTuning.CHASE,
        end = end,
    )
}

/** Faster with distance, and a little faster again every time round. Never by leaps. */
internal fun speedAt(x: Float): Float {
    val gone = x.coerceAtLeast(0f)
    val grown = 1 - exp(-gone / RunTuning.SPEED_GROWS_OVER)
    val laps = gone / (PlaceTuning.LENGTH * PlaceDomain.entries.size)
    val steady = RunTuning.FIRST_SPEED + (RunTuning.TOP_SPEED - RunTuning.FIRST_SPEED) * grown
    return steady * (1 + laps.coerceAtMost(PlaceTuning.FASTEST_LAP) * PlaceTuning.LAP_FASTER)
}
