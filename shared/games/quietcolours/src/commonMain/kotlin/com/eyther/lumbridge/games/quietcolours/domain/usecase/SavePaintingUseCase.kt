package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingProgressDomain

class SavePaintingUseCase(private val paintingProgressDataSource: PaintingProgressDataSource) {

    suspend operator fun invoke(painting: PaintingDomain) =
        paintingProgressDataSource.saveProgress(
            pictureId = painting.picture.id,
            progress = PaintingProgressDomain(painted = painting.painted),
        )
}
