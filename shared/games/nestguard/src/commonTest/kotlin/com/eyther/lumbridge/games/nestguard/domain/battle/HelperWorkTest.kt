package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.DustTuning
import com.eyther.lumbridge.games.nestguard.domain.HelperTuning
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** One helper or two beside a straight path, and dust put exactly where it matters. */
class HelperWorkTest {
    private val path = NestRoute(listOf(BoardSpot(-40f, 100f), BoardSpot(430f, 100f)))
    private val board = NestBoard(
        map = NestMap(entrances = listOf(listOf(path)), spots = listOf(BoardSpot(160f, 150f))),
        dice = Dice(seed = 1),
    )
    private val helperWork = HelperWork(board)
    private val dustWork = DustWork(board)

    @Test
    fun steamAndBroomsMissMothsButSpinesReachThem() {
        val hurt = HelperDomain.entries.associateWith { helper ->
            board.helpers.clear()
            board.foes.clear()
            stand(helper)
            val moth = come(DustDomain.MOTH)
            play(seconds = 1f)
            moth.health < moth.fullHealth
        }

        assertEquals(setOf(HelperDomain.MOSS, HelperDomain.WICK), hurt.filterValues { it }.keys)
    }

    @Test
    fun teaRainWetsMothsToo() {
        stand(HelperDomain.PIP, way = WayDomain.TEA_RAIN)
        val moth = come(DustDomain.MOTH)

        play(seconds = 1f)

        assertTrue(moth.health < moth.fullHealth)
    }

    @Test
    fun spinesBounceOffClumpsButTheBigThornDoesNot() {
        stand(HelperDomain.MOSS)
        val clump = come(DustDomain.CLUMP, toughness = 50f)
        play(seconds = 0.1f)
        val spine = HelperTuning.stats(helper = HelperDomain.MOSS, level = 3).damage
        assertTrue(clump.fullHealth - clump.health < spine * 0.5f)

        board.helpers.clear()
        board.foes.clear()
        stand(HelperDomain.MOSS, way = WayDomain.BIG_THORN)
        val other = come(DustDomain.CLUMP, toughness = 50f)
        play(seconds = 0.1f)
        val thorn = HelperTuning.stats(WayDomain.BIG_THORN).damage
        assertEquals(thorn, other.fullHealth - other.health, 0.5f)
    }

    @Test
    fun nobodyHitsASneakUntilWickShowsIt() {
        stand(HelperDomain.MOSS)
        val sneak = come(DustDomain.SNEAK, toughness = 50f)
        play(seconds = 1f)
        assertTrue(sneak.hidden)
        assertEquals(sneak.fullHealth, sneak.health)

        stand(HelperDomain.WICK)
        play(seconds = 1f)
        assertFalse(sneak.hidden)
        assertTrue(sneak.health < sneak.fullHealth)
    }

    @Test
    fun wickSlowsAndBramSweepsBack() {
        val alone = come(DustDomain.BUNNY, toughness = 50f)
        play(seconds = 1f)
        val walked = alone.distance

        for (helper in listOf(HelperDomain.WICK, HelperDomain.BRAM)) {
            board.helpers.clear()
            board.foes.clear()
            stand(helper)
            val bunny = come(DustDomain.BUNNY, toughness = 50f)
            play(seconds = 1f)
            assertTrue(bunny.distance < walked - 10, "$helper: ${bunny.distance} of $walked")
        }
    }

    @Test
    fun aDoorstopHoldsWhatWalksForAWhileAndMothsNotAtAll() {
        val bram = stand(HelperDomain.BRAM, way = WayDomain.DOORSTOP)
        bram.doorstop = helperWork.doorstop(bram.at)
        val clump = come(DustDomain.CLUMP, toughness = 50f)
        val moth = come(DustDomain.MOTH, toughness = 50f)

        play(seconds = 5f)
        assertTrue(clump.at.x < 160)
        assertTrue(moth.at.x > 200)

        play(seconds = 60f)
        assertTrue(clump.left <= 0, "It never got past")
    }

    @Test
    fun theNightLightHurriesTheOthers() {
        fun damage(): Float {
            board.foes.clear()
            val bunny = come(DustDomain.BUNNY, toughness = 90f)
            play(seconds = 2f)
            return bunny.fullHealth - bunny.health
        }
        val moss = stand(HelperDomain.MOSS)
        val alone = damage()
        moss.wait = 0f
        stand(HelperDomain.WICK, way = WayDomain.NIGHT_LIGHT)

        assertTrue(damage() > alone * 1.2f)
    }

    @Test
    fun aHelperThatSleepsDoesNothing() {
        stand(HelperDomain.MOSS).asleepFor = 3f
        val bunny = come(DustDomain.BUNNY, toughness = 50f)

        play(seconds = 1f)

        assertEquals(bunny.fullHealth, bunny.health)
    }

    @Test
    fun aBundleFallsApart() {
        val bundle = come(DustDomain.BUNDLE)

        val left = dustWork.leftovers(bundle)

        assertEquals(DustTuning.CRUMBS_IN_A_BUNDLE, left.size)
        assertTrue(left.all { it.dust == DustDomain.CRUMB && it.wave == bundle.wave })
        assertEquals(emptyList(), dustWork.leftovers(come(DustDomain.BUNNY)))
    }

    private fun stand(helper: HelperDomain, way: WayDomain? = null): NestHelper {
        val built = BuiltDomain(spot = 0, helper = helper, level = 3, way = way)
        val stats = way?.let(HelperTuning::stats) ?: HelperTuning.stats(helper = helper, level = 3)
        return NestHelper(built = built, at = board.map.spots.first(), stats = stats)
            .also { board.helpers += it }
    }

    private fun come(dust: DustDomain, toughness: Float = 1f): NestFoe = NestFoe(
        dust = dust,
        stats = DustTuning.stats(dust),
        route = path,
        wave = 0,
        toughness = toughness,
        side = 0f,
        distance = 170f,
    ).also { board.foes += it }

    private fun play(seconds: Float) = repeat((seconds / NestTuning.STEP_SECONDS).toInt()) {
        helperWork.onStep(NestTuning.STEP_SECONDS)
        dustWork.onStep(NestTuning.STEP_SECONDS)
    }
}
