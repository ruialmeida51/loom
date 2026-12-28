package com.eyther.lumbridge.games.buttonbox.domain.model

/** Something lying in the box. Its [id] stays the same while it falls and is swapped. */
sealed interface BoxPieceDomain {
    val id: Int

    data class Button(
        override val id: Int,
        val kind: ButtonKindDomain,
        val wrap: BoxWrapDomain? = null,
    ) : BoxPieceDomain

    data class Tool(override val id: Int, val tool: BoxToolDomain) : BoxPieceDomain

    /** Stays where it is until something beside it goes, once for each of its [lids]. */
    data class Tin(override val id: Int, val lids: Int) : BoxPieceDomain

    /** Nothing breaks it. It leaves the box when it reaches the lowest place of its column. */
    data class Key(override val id: Int) : BoxPieceDomain

    /**
     * One of the places a boss takes. It neither falls nor moves with a swap.
     *
     * @param part which of its places, row by row.
     */
    data class Boss(
        override val id: Int,
        val boss: BoxBossDomain,
        val part: Int,
    ) : BoxPieceDomain
}
