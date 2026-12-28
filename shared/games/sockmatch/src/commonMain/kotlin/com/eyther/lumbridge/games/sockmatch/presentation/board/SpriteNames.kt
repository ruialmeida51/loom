package com.eyther.lumbridge.games.sockmatch.presentation.board

import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain

internal const val INSIDE_OUT = "sock_inside_out"

// What the name of a golden sock ends with.
internal const val GOLD = "_gold"

internal val SockKindDomain.sprite: String get() = "sock_${name.lowercase()}"

internal val SockKindDomain.roll: String get() = "roll_${name.lowercase()}"

internal val LaunderetteThingDomain.sprite: String get() = "thing_${name.lowercase()}"

internal const val SHY = "sock_shy"
internal const val SHY_EYES = "shy_eyes"
internal const val TIE = "tie"

internal fun ice(left: Int): String = "ice_$left"

internal val RareSockDomain.sprite: String get() = "rare_${name.lowercase()}"
