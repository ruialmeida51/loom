package com.eyther.lumbridge.games.sockmatch.presentation.board

import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain

internal const val INSIDE_OUT = "sock_inside_out"

// What the name of a golden sock ends with.
internal const val GOLD = "_gold"

internal val SockKindDomain.sprite: String get() = "sock_${name.lowercase()}"

internal val SockKindDomain.roll: String get() = "roll_${name.lowercase()}"

internal val LaunderetteThingDomain.sprite: String get() = "thing_${name.lowercase()}"
