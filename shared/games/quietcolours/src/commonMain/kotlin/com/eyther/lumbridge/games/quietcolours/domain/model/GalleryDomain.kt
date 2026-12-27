package com.eyther.lumbridge.games.quietcolours.domain.model

/** @param current The picture to carry on with, or to begin. */
data class GalleryDomain(val current: PaintingDomain, val others: List<PaintingDomain>) {
    val big: List<PaintingDomain> = others.filter { it.pieceCount >= BIG_FROM }
    val small: List<PaintingDomain> = others - big.toSet()
    val pictureCount: Int = others.size + 1
    val finishedCount: Int = (others + current).count { it.finished }

    companion object {
        // This many pieces take more than an evening, and nobody gets far without zooming in.
        const val BIG_FROM = 500
    }
}
