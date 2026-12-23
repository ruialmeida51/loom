package com.eyther.lumbridge.games.quietcolours.domain.datasource

import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceMapDomain

/** Works out what shows where in a picture. */
interface PieceMapDataSource {
    suspend fun getPieceMap(picture: PictureDomain): PieceMapDomain
}
