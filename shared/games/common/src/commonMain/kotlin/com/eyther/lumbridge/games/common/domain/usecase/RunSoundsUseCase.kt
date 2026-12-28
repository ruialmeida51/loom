package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameVolumesDataSource
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** The games can be heard for as long as this runs. */
class RunSoundsUseCase(
    private val gameVolumesDataSource: GameVolumesDataSource,
    private val gameSoundsDataSource: GameSoundsDataSource,
    private val gameMusicDataSource: GameMusicDataSource,
) {
    suspend operator fun invoke() = coroutineScope {
        // First, or somebody who wants it quiet hears the first note.
        gameVolumesDataSource.load()
        launch { gameSoundsDataSource.run() }
        launch { gameMusicDataSource.run() }
        Unit
    }
}
