package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormCrumb
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StormArmsTest {
    private val cushion = StormWeaponDomain.CUSHION

    @Test
    fun everyWeaponHurtsSomebodyFromItsFirstLevelOn() {
        for (weapon in StormWeaponDomain.entries - cushion) {
            assertTrue(harmOf(weapon, StormArmDomain()) > 0, "$weapon does nothing")
        }
    }

    @Test
    fun everyWeaponGetsBetterAndEvolvesIntoSomethingMuchBetter() {
        for (weapon in StormWeaponDomain.entries - cushion) {
            val first = harmOf(weapon, StormArmDomain())
            val last = harmOf(weapon, StormArmDomain(level = StormTuning.LAST_LEVEL))
            val evolved = harmOf(
                weapon,
                StormArmDomain(level = StormTuning.LAST_LEVEL, evolved = true),
            )
            assertTrue(last > first * 1.5f, "$weapon: $first, then only $last")
            assertTrue(evolved > last * 1.2f, "$weapon: $last, then only $evolved")
        }
    }

    @Test
    fun aCushionTakesTheHitAndGivesItBack() {
        val night = TestNight.with(cushion)
        val foe = night.foe(x = 30f, y = 0f)

        assertFalse(night.arms.takesHit())
        night.fire(seconds = 0.1f)
        assertTrue(night.arms.takesHit())

        assertEquals(listOf(foe), night.hits)
        assertFalse(night.arms.takesHit())
    }

    @Test
    fun theTorchStopsWhoeverIsInFront() {
        val night = TestNight.with(StormWeaponDomain.TORCH)
        val before = night.foe(x = 80f, y = 0f)
        val behind = night.foe(x = -80f, y = 0f)

        night.fire(seconds = 0.1f)

        assertTrue(before.stopped)
        assertFalse(behind.stopped)
    }

    @Test
    fun aHangerComesBackThroughTheSamePerson() {
        val night = TestNight.with(StormWeaponDomain.HANGER)
        val foe = night.foe(x = 60f, y = 0f)

        night.fire(seconds = 1.6f)

        assertEquals(2, night.hits.count { it == foe })
    }

    @Test
    fun theRobotTakesCrumbsFromFarAway() {
        val night = TestNight.with(StormWeaponDomain.ROBOT)
        night.foe(x = 200f, y = 0f)
        val crumb = StormCrumb(x = 190f, y = 0f, worth = 1)
        night.field.crumbs += crumb

        night.fire(seconds = 2f)

        assertTrue(crumb.pulled > 0)
    }

    @Test
    fun theFloorOnlyHoldsSoMuchCoffee() {
        val night = TestNight.with(
            weapon = StormWeaponDomain.PUDDLE,
            arm = StormArmDomain(level = 5, evolved = true),
            night = StormNightDomain(
                hero = StormHeroDomain.PIP,
                life = 100f,
                items = StormItemDomain.entries.associateWith { it.most },
                ideas = setOf(StormIdeaDomain.SLOW_COOKING, StormIdeaDomain.DEEP_BREATH),
            ),
            upgrades = StormUpgradeDomain.entries.associateWith { it.most },
        )
        night.foe(x = 60f, y = 0f)

        night.fire(seconds = 30f)

        assertEquals(StormTuning.MOST_POOLS, night.field.pools.size)
    }

    // A small crowd all around, some of it close.
    private fun harmOf(weapon: StormWeaponDomain, arm: StormArmDomain): Float {
        val night = TestNight.with(weapon, arm)
        val foes = List(48) { index ->
            val away = 45f + index % 6 * 24
            night.foe(x = cos(index * 0.7f) * away, y = sin(index * 0.7f) * away)
        }
        night.fire(seconds = 24f)
        return foes.sumOf { (it.mostLife - it.life).toDouble() }.toFloat()
    }
}
