package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StormCrowdTest {
    @Test
    fun aStampedeRunsPastAndIsGone() {
        val night = TestNight.with()
        night.crowd.addStampede()
        assertTrue(night.field.foes.size >= 14)

        repeat(30 * 8) { walk(night) }

        assertTrue(night.field.foes.isEmpty())
    }

    @Test
    fun aRingClosesSlowlyAndGivesUp() {
        val night = TestNight.with()
        night.crowd.addRing()
        val foes = night.field.foes.toList()
        assertEquals(StormTuning.RING, foes.size)

        repeat(30 * 5) { walk(night) }
        assertTrue(foes.all { night.field.distance(it.x, it.y) > 60 })

        repeat(30 * 9) { walk(night) }
        assertTrue(night.field.foes.isEmpty())
    }

    @Test
    fun theFridgeThrowsAllAroundAndTheGnomeStraightAhead() {
        assertEquals(StormTuning.SPITS, spitsOf(StormBossDomain.FRIDGE, seconds = 2.2f))
        assertEquals(3, spitsOf(StormBossDomain.GNOME, seconds = 2.2f))
        assertEquals(0, spitsOf(StormBossDomain.BIG_BUN, seconds = 2.2f))
    }

    @Test
    fun aStoppedClockStopsThemAll() {
        val night = TestNight.with()
        night.crowd.addRing()
        night.crowd.addBoss(StormBossDomain.GNOME)
        night.field.stoppedFor = 5f
        val before = night.field.foes.map { it.x to it.y }

        walk(night)

        assertEquals(before, night.field.foes.map { it.x to it.y })
    }

    @Test
    fun everyRoomEndsWithSomebodyOfItsOwn() {
        val last = StormRoomDomain.entries.map { it.bosses.last() }

        assertEquals(StormRoomDomain.entries.size, last.toSet().size)
        assertTrue(StormRoomDomain.entries.all { it.bosses.size == StormTuning.bossTimes.size })
    }

    @Test
    fun aBossCannotBeLeftBehind() {
        for (boss in StormBossDomain.entries) {
            val night = TestNight.with()
            night.crowd.addBoss(boss)
            repeat(30 * 60) {
                night.field.x += night.field.rules.walk * TestNight.FRAME
                walk(night)
            }
            val foe = night.field.foes.single { it.boss == boss }
            assertTrue(night.field.distance(foe.x, foe.y) < 650, "$boss is lost")
        }
    }

    private fun spitsOf(boss: StormBossDomain, seconds: Float): Int {
        val night = TestNight.with()
        night.crowd.addBoss(boss)
        repeat((seconds / TestNight.FRAME).toInt()) { walk(night) }
        return night.field.spits.size
    }

    private fun walk(night: TestNight) {
        night.field.grid.fill(night.field.foes)
        night.crowd.walk(TestNight.FRAME)
    }
}
