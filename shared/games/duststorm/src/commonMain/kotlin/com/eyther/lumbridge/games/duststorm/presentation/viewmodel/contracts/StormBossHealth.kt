package com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain

/** @param left from 1 down to 0. */
data class StormBossHealth(val boss: StormBossDomain, val left: Float)
