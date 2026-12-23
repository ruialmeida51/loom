package com.eyther.lumbridge.games.duststorm.data.local

import com.eyther.lumbridge.games.duststorm.data.local.mapper.toDomain
import com.eyther.lumbridge.games.duststorm.data.local.mapper.toSaved
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedStorm
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json

class SavedStormTest {
    @Test
    fun aNightComesBackAsItWasLeft() {
        val save = StormSaveDomain(
            buttons = 384,
            upgrades = mapOf(StormUpgradeDomain.ARMS to 3),
            longest = 742.5f,
            beaten = setOf(StormBossDomain.BIG_BUN),
            evolved = setOf(StormWeaponDomain.DUCKS),
            hero = StormHeroDomain.PIP,
            walksAlone = true,
            night = StormNightDomain(
                hero = StormHeroDomain.PIP,
                life = 61.5f,
                seconds = 250f,
                level = 12,
                weapons = mapOf(
                    StormWeaponDomain.STEAM to StormArmDomain(level = 5, evolved = true),
                    StormWeaponDomain.DUCKS to StormArmDomain(level = 2),
                ),
                items = mapOf(StormItemDomain.HONEY to 2),
                owed = 1,
            ),
        )

        val text = Json.encodeToString(save.toSaved())

        assertEquals(expected = save, actual = Json.decodeFromString<SavedStorm>(text).toDomain())
    }

    @Test
    fun namesFromANewerVersionAreLeftOut() {
        val saved = SavedStorm(
            upgrades = mapOf("ARMS" to 2, "WINGS" to 1),
            beaten = listOf("DUKE", "THE_FRIDGE"),
            hero = "NOBODY",
        )

        val save = saved.toDomain()

        assertEquals(expected = mapOf(StormUpgradeDomain.ARMS to 2), actual = save.upgrades)
        assertEquals(expected = setOf(StormBossDomain.DUKE), actual = save.beaten)
        assertEquals(expected = StormHeroDomain.MOSS, actual = save.hero)
    }
}
