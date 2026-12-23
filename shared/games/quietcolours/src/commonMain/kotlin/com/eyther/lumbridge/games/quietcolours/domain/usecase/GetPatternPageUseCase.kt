package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource

/** The page of patterns someone was last looking at. */
class GetPatternPageUseCase(private val paintingProgressDataSource: PaintingProgressDataSource) {

    suspend operator fun invoke(): Int = paintingProgressDataSource.getPatternPage()
}
