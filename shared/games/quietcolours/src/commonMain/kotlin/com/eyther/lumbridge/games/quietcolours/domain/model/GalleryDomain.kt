package com.eyther.lumbridge.games.quietcolours.domain.model

/** @param current The picture to carry on with, or to begin. */
data class GalleryDomain(val current: PaintingDomain, val others: List<PaintingDomain>) {
    val pictureCount: Int = others.size + 1
    val finishedCount: Int = (others + current).count { it.finished }
}
