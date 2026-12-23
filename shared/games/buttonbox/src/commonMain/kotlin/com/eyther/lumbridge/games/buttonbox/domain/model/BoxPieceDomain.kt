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
}
