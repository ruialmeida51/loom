package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource

/** The games can be heard for as long as this runs. */
class RunSoundsUseCase(private val gameSoundsDataSource: GameSoundsDataSource) {
    suspend operator fun invoke() = gameSoundsDataSource.run()
}
