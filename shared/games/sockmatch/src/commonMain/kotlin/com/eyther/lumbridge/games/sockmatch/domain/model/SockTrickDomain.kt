package com.eyther.lumbridge.games.sockmatch.domain.model

/**
 * What a sock can be up to. Each comes on its own first.
 *
 * @param from the wash that has only this one.
 */
enum class SockTrickDomain(val from: Int) {
    INSIDE_OUT(from = 2),
    TIED(from = 5),
    FROZEN(from = 8),
    SHY(from = 11),
    ;

    companion object {
        /** The one that [wash] brings in. */
        fun newIn(wash: Int): SockTrickDomain? = entries.firstOrNull { it.from == wash }
    }
}
