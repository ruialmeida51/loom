package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain

/**
 * What the upgrades do for a run.
 *
 * @param closeSeconds how long the fishmonger stays close after a mistake.
 * @param bubble a level starts with one.
 */
data class EscapeGear(
    val magnetSeconds: Float = UpgradeDomain.MAGNET.at(level = 0),
    val springSeconds: Float = UpgradeDomain.SPRINGS.at(level = 0),
    val closeSeconds: Float = UpgradeDomain.HEAD_START.at(level = 0),
    val bubble: Boolean = false,
)
