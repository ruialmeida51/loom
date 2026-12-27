package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * @param grown how far one that grows, or shrinks, has come.
 * @param stairsLeft how long a fading one still works. Of no meaning for any other.
 */
data class OwnedCharmDomain(
    val charm: CharmDomain,
    val grown: Int = 0,
    val finish: FinishDomain? = null,
    val stickers: Set<StickerDomain> = emptySet(),
    val stairsLeft: Int = 0,
) {
    val isStuck: Boolean get() = StickerDomain.STUCK in stickers

    val isRented: Boolean get() = StickerDomain.RENTED in stickers

    val isFaded: Boolean get() = StickerDomain.FADING in stickers && stairsLeft == 0
}
