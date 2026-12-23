package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PictureDataSource

/**
 * What to open after a finished picture: the next drawn one still to finish, or the next pattern
 * once they are all done.
 */
class GetNextPictureUseCase(
    private val pictureDataSource: PictureDataSource,
    private val getPaintingUseCase: GetPaintingUseCase,
) {
    suspend operator fun invoke(pictureId: String): String {
        val number = GetPatternUseCase.numberOf(pictureId)
        if (number != null) return GetPatternUseCase.idOf(number + 1)
        val ids = pictureDataSource.getPictures().map { it.id }
        val later = ids.drop(ids.indexOf(pictureId) + 1) + ids.takeWhile { it != pictureId }

        return later.firstOrNull { !getPaintingUseCase(pictureId = it).finished }
            ?: GetPatternUseCase.idOf(1)
    }
}
