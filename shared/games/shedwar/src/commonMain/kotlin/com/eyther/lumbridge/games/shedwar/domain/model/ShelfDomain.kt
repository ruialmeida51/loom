package com.eyther.lumbridge.games.shedwar.domain.model

import com.eyther.lumbridge.games.shedwar.domain.battle.Turret

/** What can be bought next for the shelf on the shed. */
sealed interface ShelfDomain {
    /** The newest turret, in an empty place or instead of the oldest one. */
    data class Turret(val cost: Int) : ShelfDomain

    /** One more place, once every place has the newest turret. */
    data class Place(val cost: Int) : ShelfDomain

    data object Full : ShelfDomain
}
