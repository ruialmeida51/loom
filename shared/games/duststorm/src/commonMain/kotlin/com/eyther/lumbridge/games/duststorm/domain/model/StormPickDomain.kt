package com.eyther.lumbridge.games.duststorm.domain.model

/** One thing to choose at a new level, or to find in a chest. */
sealed interface StormPickDomain {
    data class Weapon(val weapon: StormWeaponDomain) : StormPickDomain
    data class Item(val item: StormItemDomain) : StormPickDomain
    data class Evolve(val weapon: StormWeaponDomain) : StormPickDomain
    data object Polish : StormPickDomain
    data object Biscuit : StormPickDomain
    data object Buttons : StormPickDomain
}
