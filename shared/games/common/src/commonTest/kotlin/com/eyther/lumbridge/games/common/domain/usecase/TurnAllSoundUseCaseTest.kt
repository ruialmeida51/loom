package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.common.data.sound.CommonGameMusicDataSource
import com.eyther.lumbridge.games.common.data.sound.CommonGameSoundsDataSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class TurnAllSoundUseCaseTest {
    private val saves = GameSaveFixture()
    private val sounds = CommonGameSoundsDataSource(gameSaveDataSource = saves)
    private val music = CommonGameMusicDataSource(gameSaveDataSource = saves)
    private val turnAllSound = TurnAllSoundUseCase(
        gameSoundsDataSource = sounds,
        gameMusicDataSource = music,
    )

    @Test
    fun oneTapSilencesEverythingAndTheNextBringsItBack() = runTest {
        turnAllSound()
        assertHeard(sounds = false, music = false)
        assertEquals(setOf("sound", "music"), saves.saved.keys)

        turnAllSound()
        assertHeard(sounds = true, music = true)
        assertTrue(saves.saved.isEmpty())
    }

    @Test
    fun musicThatWasOffStaysOff() = runTest {
        music.turn(on = false)

        turnAllSound()
        assertHeard(sounds = false, music = false)
        turnAllSound()
        assertHeard(sounds = true, music = false)
    }

    @Test
    fun soundsThatWereOffStayOffEvenAfterSeveralTurns() = runTest {
        sounds.turn(on = false)

        repeat(4) { turnAllSound() }
        assertHeard(sounds = false, music = true)
    }

    @Test
    fun bothTurnedOffByHandComeBackTogether() = runTest {
        sounds.turn(on = false)
        music.turn(on = false)

        turnAllSound()
        assertHeard(sounds = true, music = true)
    }

    @Test
    fun aSwitchOnTheGamesPageAfterMutingHasTheLastWord() = runTest {
        turnAllSound()
        sounds.turn(on = true)
        assertHeard(sounds = true, music = false)

        // The music was only muted before this; now it counts as off.
        turnAllSound()
        turnAllSound()
        assertHeard(sounds = true, music = false)
    }

    private fun assertHeard(sounds: Boolean, music: Boolean) {
        assertEquals(sounds, this.sounds.on.value)
        assertEquals(music, this.music.on.value)
    }
}
