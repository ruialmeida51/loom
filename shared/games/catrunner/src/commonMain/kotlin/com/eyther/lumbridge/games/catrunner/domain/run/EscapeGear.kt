package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.FeelTuning

/**
 * What the small upgrades and the looks do for a run.
 *
 * @param powerSeconds how long a power lasts.
 * @param magnetReach how far a magnet pulls.
 * @param closeSeconds how long the fishmonger stays close after a bump.
 * @param bubble a level starts with one.
 */
data class EscapeGear(
    val powerSeconds: Float = FeelTuning.POWER_SECONDS,
    val magnetReach: Float = FeelTuning.MAGNET_REACH,
    val closeSeconds: Float = FeelTuning.CLOSE_SECONDS,
    val bubble: Boolean = false,
)
