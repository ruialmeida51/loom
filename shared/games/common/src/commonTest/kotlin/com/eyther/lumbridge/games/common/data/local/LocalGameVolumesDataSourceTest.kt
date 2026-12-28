package com.eyther.lumbridge.games.common.data.local

import com.eyther.lumbridge.games.common.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class LocalGameVolumesDataSourceTest {
    private val saves = GameSaveFixture()

    @Test
    fun whatWasSetIsThereNextTime() = runTest {
        val volumes = GameVolumesDomain(on = false, music = 0.25f, effects = 1f)
        LocalGameVolumesDataSource(saves).change(volumes)

        assertEquals(volumes, loaded())
    }

    @Test
    fun aGameThatWasTurnedOffBeforeThereWereVolumesStaysQuiet() = runTest {
        saves.saved["music"] = "off"
        assertEquals(0f, loaded().music)
        assertEquals(GameVolumesDomain().effects, loaded().effects)

        // Somebody then silenced the rest inside a game. One tap brings back only the effects.
        saves.saved["sound"] = "muted"
        assertEquals(GameVolumesDomain(on = false, music = 0f), loaded())
    }

    @Test
    fun aGameThatWasSilencedInOneTapComesBackInOne() = runTest {
        saves.saved["music"] = "muted"
        saves.saved["sound"] = "muted"
        assertEquals(GameVolumesDomain(on = false), loaded())

        // Or somebody had already brought back the music alone.
        saves.saved.remove("music")
        assertEquals(GameVolumesDomain(effects = 0f), loaded())
    }

    @Test
    fun aSaveThatCannotBeReadIsAsNew() = runTest {
        saves.saved["volumes"] = "loud"
        assertEquals(GameVolumesDomain(), loaded())
    }

    private suspend fun loaded(): GameVolumesDomain =
        LocalGameVolumesDataSource(saves).also { it.load() }.volumes.value
}
