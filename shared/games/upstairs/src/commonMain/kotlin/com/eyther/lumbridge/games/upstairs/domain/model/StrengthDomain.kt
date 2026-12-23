package com.eyther.lumbridge.games.upstairs.domain.model

/** A number on a card, before and after it is sharpened. */
data class StrengthDomain(val plain: Int, val sharp: Int = plain) {
    fun of(held: HeldCardDomain): Int = if (held.sharp) sharp else plain
}
