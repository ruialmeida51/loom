package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.GameMusicDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameSoundsDataSource
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** One switch for the noises and the music. Back on, it is again what it was before. */
class TurnAllSoundUseCase(
    private val gameSoundsDataSource: GameSoundsDataSource,
    private val gameMusicDataSource: GameMusicDataSource,
) {
    // Two quick taps are off and on again, never half of each.
    private val turning = Mutex()

    suspend operator fun invoke() = turning.withLock {
        if (gameSoundsDataSource.on.value || gameMusicDataSource.on.value) {
            gameSoundsDataSource.mute()
            gameMusicDataSource.mute()
        } else {
            comeBack()
        }
    }

    // Somebody who turned both off by hand gets both.
    private suspend fun comeBack() {
        val soundsBack = gameSoundsDataSource.unmute()
        val musicBack = gameMusicDataSource.unmute()
        if (soundsBack || musicBack) return
        gameSoundsDataSource.turn(on = true)
        gameMusicDataSource.turn(on = true)
    }
}
