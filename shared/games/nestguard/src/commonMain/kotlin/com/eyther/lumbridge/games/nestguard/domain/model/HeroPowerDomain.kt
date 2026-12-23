package com.eyther.lumbridge.games.nestguard.domain.model

/** What a hero does right now. [pause] is in seconds and [reach] in board units. */
data class HeroPowerDomain(val damage: Double, val pause: Float, val reach: Float)
