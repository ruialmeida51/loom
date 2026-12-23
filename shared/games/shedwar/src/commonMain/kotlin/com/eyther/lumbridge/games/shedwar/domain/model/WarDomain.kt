package com.eyther.lumbridge.games.shedwar.domain.model

/** Which war this is. */
sealed interface WarDomain {
    data class NextDoor(val feud: FeudDomain) : WarDomain

    data class Street(val street: StreetDomain) : WarDomain
}
