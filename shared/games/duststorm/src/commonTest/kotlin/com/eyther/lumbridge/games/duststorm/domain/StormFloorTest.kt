package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormBox
import com.eyther.lumbridge.games.duststorm.domain.night.StormEffect
import com.eyther.lumbridge.games.duststorm.domain.night.StormLoot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StormFloorTest {
    @Test
    fun aBoxBreaksWhenTheHeroGetsThere() {
        val night = TestNight.with()
        night.field.boxes += StormBox(x = 20f, y = 0f, look = 0)

        night.floor.gather(TestNight.FRAME)

        assertTrue(night.field.boxes.isEmpty())
        assertEquals(1, night.field.night.boxes)
        assertTrue(night.field.effects.any { it is StormEffect.Broke })
    }

    @Test
    fun boxesTurnUpButNeverTooMany() {
        val night = TestNight.with()

        repeat(6_000) { night.floor.gather(TestNight.FRAME) }

        assertEquals(StormTuning.MOST_BOXES, night.field.boxes.size)
    }

    @Test
    fun whatLiesAboutFitsInAFullBagButOnlyOnce() {
        val full = StormItemDomain.entries.filter { it != StormItemDomain.SLIPPERS }
            .take(StormTuning.MOST_ITEMS)
            .associateWith { 1 }
        val night = TestNight.with(
            night = StormNightDomain(hero = StormHeroDomain.PIP, life = 100f, items = full),
        )
        val slippers = night.floor.lying.first { it.item == StormItemDomain.SLIPPERS }
        night.field.x = slippers.x
        night.field.y = slippers.y

        repeat(3) { night.floor.gather(TestNight.FRAME) }

        assertEquals(1, night.field.night.item(StormItemDomain.SLIPPERS))
        assertEquals(setOf(StormItemDomain.SLIPPERS), night.field.night.taken)
        assertFalse(night.floor.lying.any { it.item == StormItemDomain.SLIPPERS })
    }

    @Test
    fun aClockStopsEverybodyAndAChilliBreathesFire() {
        val night = TestNight.with()
        val foe = night.foe(x = 60f, y = 0f)
        night.field.loot += StormLoot(loot = StormLootDomain.CLOCK, x = 0f, y = 0f)
        night.field.loot += StormLoot(loot = StormLootDomain.CHILLI, x = 0f, y = 0f)

        night.floor.gather(TestNight.FRAME)
        night.fire(seconds = 1f)

        assertEquals(StormTuning.CLOCK_SECONDS, night.field.stoppedFor)
        assertTrue(foe in night.hits)
    }

    @Test
    fun buttonsAreWorthMoreToTheLandlordAndInTheGarden() {
        val garden = StormNightDomain(
            hero = StormHeroDomain.LANDLORD,
            life = 100f,
            room = StormRoomDomain.GARDEN,
        )
        val night = TestNight.with(night = garden)
        night.field.loot += StormLoot(loot = StormLootDomain.PURSE, x = 0f, y = 0f)

        night.floor.gather(TestNight.FRAME)

        assertTrue(night.field.night.buttons in 20..21, "${night.field.night.buttons}")
    }
}
