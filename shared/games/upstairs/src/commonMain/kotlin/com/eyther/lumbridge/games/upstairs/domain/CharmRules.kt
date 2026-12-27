package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain

/**
 * What one charm does, as the catalogue has it.
 *
 * @param starts how grown it is when it is bought.
 * @param breaks one time out of this many it is gone after a stair. 0 when it never is.
 * @param crumbles it is gone once there is nothing left of it.
 */
data class CharmRules(
    val rarity: RarityDomain,
    val effect: CharmEffectDomain,
    val growth: List<GrowthDomain> = emptyList(),
    val starts: Int = 0,
    val crumbles: Boolean = false,
    val breaks: Int = 0,
)
