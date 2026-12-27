package com.eyther.lumbridge.games.duststorm.presentation

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.presentation.board.BUTTON_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.CHEST_OPEN_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.CoverGuests
import com.eyther.lumbridge.games.duststorm.presentation.board.DAWN_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.POLISH_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

/** Everything the game asks its sheet for is on it. A name that is not stops the game. */
class PicturesTest {

    @Test
    fun everythingHasItsPicture() = runTest {
        assertEquals(emptySet(), names().toSet() - drawn())
    }

    private suspend fun drawn(): Set<String> =
        Res.readBytes("files/pixels/storm.txt").decodeToString().lines()
            .map { it.substringBefore(' ') }
            .toSet()

    private fun names(): List<String> = buildList {
        addAll(StormHeroDomain.entries.map { it.sprite })
        addAll(StormWeaponDomain.entries.map { it.sprite })
        addAll(StormItemDomain.entries.map { it.sprite })
        addAll(StormIdeaDomain.entries.map { it.sprite })
        addAll(StormUpgradeDomain.entries.map { it.sprite })
        addAll(StormLootDomain.entries.map { it.sprite })
        addAll(StormBossDomain.entries.map { it.sprite })
        addAll(StormRoomDomain.entries.map { it.sprite })
        addAll(StormFindDomain.entries.map { it.sprite })
        addAll(CoverGuests.map { (name) -> name })
        addAll(listOf(BUTTON_SPRITE, POLISH_SPRITE, CHEST_OPEN_SPRITE, DAWN_SPRITE))
    }
}
