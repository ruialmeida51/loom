package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.HelperTuning
import com.eyther.lumbridge.games.nestguard.domain.NestBot
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.PowerTuning
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestRunDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NestBattleTest {
    private val everything = NestProgressDomain(stars = LevelDomain.entries.associateWith { 3 })
    private val pillow = PlaceDomain.Level(LevelDomain.THE_PILLOW)

    @Test
    fun buildingCostsButtonsAndSellingGivesPartOfThemBack() {
        val battle = battle()
        val before = battle.buttons

        assertTrue(battle.onBuild(spot = 0, helper = HelperDomain.MOSS))
        assertFalse(battle.onBuild(spot = 0, helper = HelperDomain.MOSS), "Somebody is there")
        val price = HelperTuning.price(HelperDomain.MOSS)
        assertEquals(before - price, battle.buttons)

        assertTrue(battle.onSell(0))
        assertNull(battle.helperOn(0))
        assertEquals(before - price + (price * NestTuning.SOLD_PART).toInt(), battle.buttons)
    }

    @Test
    fun nobodyIsBuiltWithoutTheButtonsOrBeforeTheyJoined() {
        val start = NestBattle(
            place = PlaceDomain.Level(LevelDomain.UNDER_THE_TABLE),
            progress = NestProgressDomain(),
            dice = Dice(seed = 1),
        )
        assertFalse(start.onBuild(spot = 0, helper = HelperDomain.WICK))

        val poor = battle(run = run(buttons = 10))
        assertFalse(poor.onBuild(spot = 0, helper = HelperDomain.MOSS))
        assertEquals(10, poor.buttons)
    }

    @Test
    fun atTheTopOnlyOneOfItsOwnTwoWaysCanBePicked() {
        val battle = battle(run = run(buttons = 5_000))
        battle.onBuild(spot = 0, helper = HelperDomain.PIP)
        assertFalse(battle.onWay(spot = 0, way = WayDomain.PRESSURE), "Too early")
        assertTrue(battle.onLevelUp(0))
        assertTrue(battle.onLevelUp(0))
        assertFalse(battle.onLevelUp(0), "Three levels are all there are")

        assertFalse(battle.onWay(spot = 0, way = WayDomain.WHIRL))
        assertTrue(battle.onWay(spot = 0, way = WayDomain.PRESSURE))
        assertFalse(battle.onWay(spot = 0, way = WayDomain.TEA_RAIN))
        assertEquals(WayDomain.PRESSURE, battle.helperOn(0)?.way)
    }

    @Test
    fun theFirstWaveWaitsAndCallingTheNextOneEarlyPays() {
        val battle = battle()
        battle.onFrame(60f)
        assertEquals(0, battle.wavesCome)

        battle.onNextWave()
        battle.onFrame(1f)
        val before = battle.buttons
        val early = battle.earlyButtons
        assertTrue(early >= NestTuning.WAVE_SECONDS.toInt() - 2)
        battle.onNextWave()
        assertEquals(2, battle.wavesCome)
        assertTrue(battle.buttons >= before + early)

        battle.onFrame(NestTuning.WAVE_SECONDS + 1)
        assertEquals(3, battle.wavesCome, "It does not wait forever")
    }

    @Test
    fun aPowerNeedsTimeBeforeItIsReadyAgain() {
        val battle = battle()
        battle.onNextWave()
        assertTrue(battle.onPower(power = PowerDomain.STEAM, at = battle.map.end))
        assertFalse(battle.onPower(power = PowerDomain.STEAM, at = battle.map.end))
        assertTrue(battle.charged(PowerDomain.STEAM) < 0.1f)

        battle.onFrame(PowerTuning.readyAfter(PowerDomain.STEAM))
        assertEquals(1f, battle.charged(PowerDomain.STEAM), 0.01f)
    }

    @Test
    fun aBooSendsDustBack() {
        val battle = battle()
        battle.onNextWave()
        battle.onFrame(6f)
        val front = battle.foes.minBy { it.left }
        val before = front.distance

        battle.onPower(power = PowerDomain.SCARE, at = front.at)
        battle.onFrame(2f)

        assertTrue(front.distance < before - 40)
    }

    @Test
    fun withNobodyThereTheDustGetsInAndTheRoundIsLost() {
        val battle = battle()
        battle.onNextWave()
        NestBot.play(battle) {}

        val result = assertNotNull(battle.over)
        assertFalse(result.won)
        assertEquals(0, battle.lives)
        assertFalse(battle.onNextWave())
    }

    @Test
    fun aRoundGoesOnFromItsLastQuietMoment() {
        val battle = battle(run = run(buttons = 2_000))
        repeat(4) { battle.onBuild(spot = it, helper = HelperDomain.MOSS) }
        battle.onLevelUp(0)
        assertEquals(3, battle.kept?.wavesCome, "Nothing has happened since")
        battle.onNextWave()
        val kept = assertNotNull(battle.kept)
        assertEquals(4, kept.built.size)

        val later = battle(run = kept)

        assertEquals(kept.buttons, later.buttons)
        assertEquals(kept.wavesCome, later.wavesCome)
        assertEquals(kept.built, later.helpers.map { it.built })
    }

    @Test
    fun theSameLuckAndTheSameChoicesEndTheSame() {
        val results = List(2) {
            val battle = battle()
            val bot = NestBot(
                battle = battle,
                team = HelperDomain.entries,
                ways = WayDomain.entries.toSet(),
            )
            NestBot.play(battle, look = bot::onLook)
            battle.over
        }

        assertEquals(results.first(), results.last())
    }

    @Test
    fun aSpotThatDoesNotExistIsRefusedQuietly() {
        val nowhere = BuiltDomain(spot = 99, helper = HelperDomain.MOSS)
        val battle = battle(run = run(buttons = 500).copy(built = listOf(nowhere)))

        assertEquals(emptyList(), battle.helpers)
        assertFalse(battle.onBuild(spot = -1, helper = HelperDomain.MOSS))
        assertFalse(battle.onSell(99))
    }

    private fun battle(run: NestRunDomain? = null) =
        NestBattle(place = pillow, progress = everything, dice = Dice(seed = 7), run = run)

    private fun run(buttons: Int) = NestRunDomain(
        place = pillow,
        wavesCome = 3,
        lives = NestTuning.LIVES,
        buttons = buttons,
        built = emptyList(),
    )
}
