package com.eyther.lumbridge.games.catrunner.domain.model

/** The fishmonger is right behind. Not one of the [mistakes] pays double. */
data class ChaseDomain(val stretch: StretchDomain, val mistakes: Int = 0)
