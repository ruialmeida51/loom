package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PictureDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain

/** Finds a picture by its id, whether someone drew it or it is made from a number. */
class GetPictureUseCase(
    private val pictureDataSource: PictureDataSource,
    private val getPatternUseCase: GetPatternUseCase,
) {
    suspend operator fun invoke(id: String): PictureDomain {
        val number = GetPatternUseCase.numberOf(id)
        return if (number != null) getPatternUseCase(number = number)
        else pictureDataSource.getPictures().first { it.id == id }
    }
}
