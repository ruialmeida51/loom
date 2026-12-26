package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormCrowd
import com.eyther.lumbridge.games.duststorm.domain.night.StormField
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage
import com.eyther.lumbridge.games.duststorm.domain.night.StormRules
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class StormNightTest {
    @Test
    fun aLevelGivesOneThingHoweverManyFingersChoose() {
        val night = StormNight(
            start = StormNightDomain(hero = StormHeroDomain.MOSS, life = 100f, owed = 1),
            upgrades = emptyMap(),
            weapons = StormWeaponDomain.entries,
            dice = Dice(seed = 1),
        )
        night.onFrame(seconds = 0.03f, way = StormWay.Still)
        val picks = assertIs<StormPage.Level>(night.page).picks

        night.onPick(picks[0])
        val chosen = night.progress
        night.onPick(picks[1])
        night.onSkip()

        assertEquals(chosen, night.progress)
    }

    // Two fingers on the dawn page, one on each button.
    @Test
    fun aNightThatWentToBedDoesNotGoOn() {
        val night = StormNight(
            start = StormNightDomain(hero = StormHeroDomain.MOSS, life = 100f),
            upgrades = emptyMap(),
            weapons = StormWeaponDomain.entries,
            dice = Dice(seed = 1),
        )
        night.onEnded()
        val ended = night.progress

        night.onNoDawn()

        assertEquals(StormPage.Over, night.page)
        assertEquals(ended, night.progress)
    }

    @Test
    fun aFullRoomTakesNobodyMoreButStillMeetsItsBoss() {
        val night = StormNightDomain(hero = StormHeroDomain.MOSS, life = 100f, seconds = 590f)
        val field = StormField()
        val crowd = StormCrowd(field = field, dice = Dice(seed = 1))
        repeat(StormTuning.MOST_FOES + 20) { crowd.add(night) }
        assertEquals(StormTuning.MOST_FOES, field.foes.size)

        crowd.add(night, crowned = true)
        crowd.addBoss(night = night, boss = StormBossDomain.DUKE)
        assertEquals(StormTuning.MOST_FOES, field.foes.size)
        assertEquals(1, field.foes.count { it.crowned })
        val duke = field.foes.single { it.boss == StormBossDomain.DUKE }

        // Now it calls its friends, who find no room.
        duke.chargeIn = -10f
        crowd.walk(
            night = night,
            rules = StormRules(upgrades = emptyMap(), night = night),
            way = StormWay.Still,
            seconds = 0.03f,
        )
        assertTrue(duke.chargeIn > 0)
        assertEquals(StormTuning.MOST_FOES, field.foes.size)
    }
}
