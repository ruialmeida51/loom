package com.eyther.lumbridge.games.quietcolours.domain.datasource

import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain

/** The pictures drawn by hand and shipped with the app. */
interface PictureDataSource {
    suspend fun getPictures(): List<PictureDomain>
}
