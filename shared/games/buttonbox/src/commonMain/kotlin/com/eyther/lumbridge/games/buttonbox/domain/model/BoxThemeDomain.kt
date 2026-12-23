package com.eyther.lumbridge.games.buttonbox.domain.model

/** What the buttons of a drawer look like. They play the same whatever they are. */
enum class BoxThemeDomain {
    SEWING,
    BOO,
    ZOO,
    ARCADE,
    UNEXPLAINED,
    ;

    companion object {
        /** Themes take turns, so [turn] can be anything from 0. */
        fun at(turn: Int): BoxThemeDomain = entries[turn % entries.size]
    }
}
