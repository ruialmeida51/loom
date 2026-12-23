package com.eyther.lumbridge.games.quietcolours.data.fixtures

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PictureDataSource
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PieceMapDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureTitleDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceMapDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceSpotDomain

/** Two pictures of three pieces: two of the first colour, one of the second. */
internal object TwoSquares : PictureDataSource, PieceMapDataSource {

    override suspend fun getPictures(): List<PictureDomain> = listOf(
        picture(id = "first"),
        picture(id = "second"),
    )

    override suspend fun getPieceMap(picture: PictureDomain): PieceMapDomain = PieceMapDomain(
        owners = intArrayOf(1, 2, 3, PieceMapDomain.NOBODY),
        width = 2,
        pointsPerUnit = 1,
        spots = listOf(9f, 5f, 7f).map { PieceSpotDomain(radius = it) },
    )

    private fun picture(id: String) = PictureDomain(
        id = id,
        title = PictureTitleDomain.STREET,
        palette = listOf(0xFF000000, 0xFFFFFFFF),
        pieces = listOf(1, 1, 2).map { PieceDomain(colour = it, outline = "M0 0H1V1Z") },
    )
}
