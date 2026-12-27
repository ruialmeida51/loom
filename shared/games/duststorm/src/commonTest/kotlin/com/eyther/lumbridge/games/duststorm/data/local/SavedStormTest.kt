package com.eyther.lumbridge.games.duststorm.data.local

import com.eyther.lumbridge.games.duststorm.data.local.mapper.toDomain
import com.eyther.lumbridge.games.duststorm.data.local.mapper.toSaved
import com.eyther.lumbridge.games.duststorm.data.local.model.SavedStorm
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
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
            lasted = mapOf(StormRoomDomain.KITCHEN to 120f),
            level = 31,
            boxes = 12,
            beaten = setOf(StormBossDomain.BIG_BUN),
            dawned = setOf(StormRoomDomain.LIVING_ROOM),
            evolved = setOf(StormWeaponDomain.DUCKS),
            hero = StormHeroDomain.PIP,
            room = StormRoomDomain.ATTIC,
            wild = true,
            walksAlone = true,
            night = StormNightDomain(
                hero = StormHeroDomain.PIP,
                life = 61.5f,
                room = StormRoomDomain.ATTIC,
                wild = true,
                seconds = 250f,
                level = 12,
                weapons = mapOf(
                    StormWeaponDomain.STEAM to StormArmDomain(level = 5, evolved = true),
                    StormWeaponDomain.DUCKS to StormArmDomain(level = 2),
                ),
                items = mapOf(StormItemDomain.HONEY to 2),
                ideas = setOf(StormIdeaDomain.PETTY),
                boxes = 3,
                refusals = 2,
                refused = setOf(
                    StormPickDomain.Weapon(StormWeaponDomain.TOAST),
                    StormPickDomain.Item(StormItemDomain.SPOON),
                ),
                owed = 1,
                thought = 2,
                taken = setOf(StormItemDomain.SPRING),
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

    @Test
    fun aSaveFromBeforeTheRoomsOpensInTheLivingRoom() {
        val old = """{"buttons":384,"longest":200.0,"night":{"hero":"PIP","life":50.0,"seconds":90.0,
            "level":4,"crumbs":3.0,"weapons":[{"weapon":"STEAM","level":2}]}}"""

        val save = Json.decodeFromString<SavedStorm>(old).toDomain()

        assertEquals(StormRoomDomain.LIVING_ROOM, save.night?.room)
        assertEquals(StormRoomDomain.LIVING_ROOM, save.room)
    }

    @Test
    fun aDawnFromBeforeTheyWereKeptStillCounts() {
        val save = Json.decodeFromString<SavedStorm>("""{"beaten":["DUKE","GNOME"]}""").toDomain()

        assertEquals(setOf(StormRoomDomain.LIVING_ROOM, StormRoomDomain.GARDEN), save.dawned)
    }

    @Test
    fun aGuestElsewhereBringsNoDawnToTheLivingRoom() {
        val night = StormNightDomain(
            hero = StormHeroDomain.MOSS,
            life = 10f,
            room = StormRoomDomain.ATTIC,
            beaten = setOf(StormBossDomain.DUKE),
        )

        assertEquals(emptySet(), StormSaveDomain().after(night).dawned)
        val won = night.copy(room = StormRoomDomain.LIVING_ROOM)
        assertEquals(setOf(StormRoomDomain.LIVING_ROOM), StormSaveDomain().after(won).dawned)
    }
}
