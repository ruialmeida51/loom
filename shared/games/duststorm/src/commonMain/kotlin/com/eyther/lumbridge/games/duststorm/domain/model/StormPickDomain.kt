package com.eyther.lumbridge.games.duststorm.domain.model

/** One thing to choose at a new level, or to find in a chest. */
sealed interface StormPickDomain {
    // Everybody wants a biscuit sooner or later, so only what is carried can be sent away.
    val canBeRefused: Boolean get() = this is Weapon || this is Item

    data class Weapon(val weapon: StormWeaponDomain) : StormPickDomain
    data class Item(val item: StormItemDomain) : StormPickDomain
    data class Evolve(val weapon: StormWeaponDomain) : StormPickDomain
    data object Polish : StormPickDomain
    data object Biscuit : StormPickDomain
    data object Buttons : StormPickDomain
}
