package com.eyther.lumbridge.games.upstairs.domain.model

/** A charm that can be had, just as it would lie on the shelf. */
data class CharmOfferDomain(
    val charm: CharmDomain,
    val finish: FinishDomain? = null,
    val stickers: Set<StickerDomain> = emptySet(),
)
