package com.eyther.lumbridge.games.upstairs.domain.model

sealed interface WareDomain {
    data class Card(val card: CardDomain) : WareDomain
    data class Keepsake(val keepsake: KeepsakeDomain) : WareDomain
    data object LoseCard : WareDomain
}
