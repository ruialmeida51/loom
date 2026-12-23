package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.NestNewsDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain

/** What a win or a loss changes, and what there is to say about it. */
internal data class NestStep(
    val progress: NestProgressDomain,
    val news: List<NestNewsDomain> = emptyList(),
)
