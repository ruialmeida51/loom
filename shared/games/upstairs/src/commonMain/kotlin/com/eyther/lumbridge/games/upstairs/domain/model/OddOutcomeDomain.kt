package com.eyther.lumbridge.games.upstairs.domain.model

sealed interface OddOutcomeDomain {
    data class Life(val amount: Int) : OddOutcomeDomain
    data class MostLife(val amount: Int) : OddOutcomeDomain
    data class Buttons(val amount: Int) : OddOutcomeDomain
    data class Fluff(val cards: Int) : OddOutcomeDomain
    data class SharpenAny(val cards: Int) : OddOutcomeDomain
    data object StrongCard : OddOutcomeDomain
    data object Keepsake : OddOutcomeDomain
    data object LoseCard : OddOutcomeDomain
}
