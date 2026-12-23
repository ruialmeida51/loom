package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PieceMapDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain

class GetPaintingUseCase(
    private val getPictureUseCase: GetPictureUseCase,
    private val pieceMapDataSource: PieceMapDataSource,
    private val paintingProgressDataSource: PaintingProgressDataSource,
) {
    suspend operator fun invoke(pictureId: String): PaintingDomain {
        val picture = getPictureUseCase(id = pictureId)
        return PaintingDomain(
            picture = picture,
            map = pieceMapDataSource.getPieceMap(picture = picture),
            painted = paintingProgressDataSource.getProgress(pictureId = pictureId).painted,
        )
    }
}
