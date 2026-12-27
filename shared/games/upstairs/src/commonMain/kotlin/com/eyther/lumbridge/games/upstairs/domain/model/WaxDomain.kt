package com.eyther.lumbridge.games.upstairs.domain.model

/** A seal on a card, next to whatever else was done to it. */
enum class WaxDomain {
    /** Pays when the card is counted. */
    GOLD,

    /** The card is counted once more. */
    RED,

    /** Held to the end of a stair, it practises the hand that beat it. */
    BLUE,

    /** Swapped away, it leaves a treat behind. */
    PURPLE,
}
