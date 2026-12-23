package com.eyther.lumbridge.games.buttonbox.domain.usecase

import com.eyther.lumbridge.games.buttonbox.domain.datasource.BoxSaveDataSource
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain

class GetBoxSaveUseCase(
    private val boxSaveDataSource: BoxSaveDataSource,
) {
    suspend operator fun invoke(): BoxSaveDomain = boxSaveDataSource.getSave() ?: BoxSaveDomain()
}
