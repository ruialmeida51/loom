package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain

/** @param built null on a free spot. */
data class SpotGlance(val at: BoardSpot, val built: BuiltDomain?, val asleep: Boolean)
