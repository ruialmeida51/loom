package com.eyther.lumbridge.games.buttonbox.domain.model

/**
 * Somebody who has moved into a drawer and does not want to leave. Whatever goes beside it hurts.
 *
 * @param size how many places it takes across and down.
 */
enum class BoxBossDomain(val size: Int) {
    /** Sits in the middle and ties up buttons. */
    GIANT_KNOT(size = 3),

    /** Flies somewhere else after every move. */
    MOTH_QUEEN(size = 2),
}
