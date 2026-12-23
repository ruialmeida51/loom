package com.eyther.lumbridge.games.upstairs.domain.model

/** One card of a deck. A [sharp] one is stronger for the rest of the climb. */
data class HeldCardDomain(val card: CardDomain, val sharp: Boolean = false) {
    val canSharpen: Boolean get() = !sharp && card != CardDomain.FLUFF
}
