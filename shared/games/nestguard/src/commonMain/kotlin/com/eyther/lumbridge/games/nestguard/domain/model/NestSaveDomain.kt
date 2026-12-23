package com.eyther.lumbridge.games.nestguard.domain.model

import kotlin.time.Instant

/** @param earnedUntil when the heroes last earned something, to work out what they did alone. */
data class NestSaveDomain(val progress: NestProgressDomain, val earnedUntil: Instant)
