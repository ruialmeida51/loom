package com.eyther.lumbridge.games.buttonbox.domain.usecase

import com.eyther.lumbridge.games.buttonbox.domain.datasource.BoxSaveDataSource
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase

class SaveBoxUseCase(
    private val boxSaveDataSource: BoxSaveDataSource,
    private val keepBestUseCase: KeepBestUseCase,
) {
    suspend operator fun invoke(save: BoxSaveDomain) {
        boxSaveDataSource.save(save)
        keepBestUseCase(game = GameDomain.BUTTON_BOX, best = save.best)
    }
}
