package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource

class SavePatternPageUseCase(private val paintingProgressDataSource: PaintingProgressDataSource) {

    suspend operator fun invoke(page: Int) =
        paintingProgressDataSource.savePatternPage(page = page)
}
