package com.eyther.lumbridge.games.upstairs.domain.model

/** What has to be true of a hand before a charm does anything. */
enum class HandNeedDomain(val holds: HandKindDomain? = null) {
    NOTHING,
    A_PAIR(holds = HandKindDomain.PAIR),
    TWO_PAIR(holds = HandKindDomain.TWO_PAIR),
    THREE_ALIKE(holds = HandKindDomain.THREE_ALIKE),
    FOUR_ALIKE(holds = HandKindDomain.FOUR_ALIKE),
    A_STRAIGHT(holds = HandKindDomain.STRAIGHT),
    A_FLUSH(holds = HandKindDomain.FLUSH),
    THREE_CARDS_AT_MOST,
    LAST_HAND,
    KIND_AGAIN,
    ALL_SUITS,
    NO_SWAPS_LEFT,
    EVERY_SIXTH_HAND,
}
