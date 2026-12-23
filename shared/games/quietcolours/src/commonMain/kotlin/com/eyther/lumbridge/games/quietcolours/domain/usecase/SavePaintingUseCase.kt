package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingProgressDomain

class SavePaintingUseCase(private val paintingProgressDataSource: PaintingProgressDataSource) {

    suspend operator fun invoke(painting: PaintingDomain) {
        val pictureId = painting.picture.id
        // The gallery carries on with the last drawn picture, whatever patterns came after it.
        if (GetPatternUseCase.numberOf(pictureId) == null) {
            paintingProgressDataSource.saveLastPictureId(pictureId = pictureId)
        }
        paintingProgressDataSource.saveProgress(
            pictureId = pictureId,
            progress = PaintingProgressDomain(painted = painting.painted),
        )
    }
}
