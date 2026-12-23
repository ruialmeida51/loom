package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PictureDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.GalleryDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** The drawn pictures, with the one to carry on first. */
class GetGalleryStreamUseCase(
    private val pictureDataSource: PictureDataSource,
    private val paintingProgressDataSource: PaintingProgressDataSource,
    private val getPaintingsStreamUseCase: GetPaintingsStreamUseCase,
) {
    operator fun invoke(): Flow<GalleryDomain> = flow {
        val pictures = pictureDataSource.getPictures()
        emitAll(
            getPaintingsStreamUseCase(pictures = pictures).map { paintings ->
                val last = paintingProgressDataSource.getLastPictureId()
                val current = paintings.firstOrNull { it.picture.id == last && !it.finished }
                    ?: paintings.firstOrNull { it.painted.isNotEmpty() && !it.finished }
                    ?: paintings.firstOrNull { !it.finished }
                    ?: paintings.first()

                GalleryDomain(current = current, others = paintings - current)
            },
        )
    }
}
