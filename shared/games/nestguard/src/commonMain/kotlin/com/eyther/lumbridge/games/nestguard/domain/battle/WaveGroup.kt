package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain

/** Some dust of one kind, one after another. */
data class WaveGroup(val dust: DustDomain, val count: Int)
