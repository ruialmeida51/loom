package com.eyther.lumbridge.games.nestguard.presentation.board

import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain

/**
 * What the player is busy with, for the board to show.
 *
 * @param chosen the spot something opened around.
 * @param reaches how far each helper that could go there would get.
 * @param pressed the one a finger rests on, or null.
 * @param calling the free spots ask for attention.
 */
internal data class BoardLook(
    val chosen: Int? = null,
    val reaches: Map<HelperDomain, Float> = emptyMap(),
    val pressed: HelperDomain? = null,
    val armed: PowerDomain? = null,
    val calling: Boolean = false,
)
