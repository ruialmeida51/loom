package com.eyther.lumbridge.games.quietcolours.domain.model

/**
 * A picture to colour, [WIDTH] by [HEIGHT] units, so it fills a phone.
 *
 * @param palette One colour for each number, as 0xAARRGGBB.
 */
data class PictureDomain(
    val id: String,
    val title: PictureTitleDomain,
    val palette: List<Long>,
    val pieces: List<PieceDomain>,
) {
    companion object {
        const val WIDTH = 360
        const val HEIGHT = 640
    }
}
