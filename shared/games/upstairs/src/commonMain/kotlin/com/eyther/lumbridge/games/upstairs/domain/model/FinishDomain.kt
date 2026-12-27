package com.eyther.lumbridge.games.upstairs.domain.model

/** How a charm or a card was finished, which adds to a hand on top of what it does. */
enum class FinishDomain {
    LACQUERED,
    GLITTER,
    RAINBOW,

    /** It takes up no place on the shelf. Never on a card. */
    SEE_THROUGH,
}
