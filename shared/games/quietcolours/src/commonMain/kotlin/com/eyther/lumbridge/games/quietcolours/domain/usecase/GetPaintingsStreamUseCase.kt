package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PieceMapDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** The given pictures with what has been coloured in each, kept up to date. */
class GetPaintingsStreamUseCase(
    private val pieceMapDataSource: PieceMapDataSource,
    private val paintingProgressDataSource: PaintingProgressDataSource,
) {
    operator fun invoke(pictures: List<PictureDomain>): Flow<List<PaintingDomain>> = flow {
        val maps = coroutineScope {
            pictures.map { async { pieceMapDataSource.getPieceMap(picture = it) } }.awaitAll()
        }
        emitAll(
            paintingProgressDataSource.streamProgress(pictures.map { it.id }).map { progress ->
                pictures.zip(maps) { picture, map ->
                    PaintingDomain(
                        picture = picture,
                        map = map,
                        painted = progress.getValue(picture.id).painted,
                    )
                }
            },
        )
    }
}
