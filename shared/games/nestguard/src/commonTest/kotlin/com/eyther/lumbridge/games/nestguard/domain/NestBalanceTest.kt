package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestMaps
import com.eyther.lumbridge.games.nestguard.domain.battle.NestResult
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestRunDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Plays whole levels with bots. The numbers these keep in place are in the tuning files. */
class NestBalanceTest {
    private val all = HelperDomain.entries
    private val teams = mapOf(
        "everybody" to all,
        "Moss, Pip" to all.take(2),
        "Moss, Wick" to listOf(HelperDomain.MOSS, HelperDomain.WICK),
        "Pip, Wick" to listOf(HelperDomain.PIP, HelperDomain.WICK),
        "Moss twice, Pip, Wick" to
            listOf(HelperDomain.MOSS, HelperDomain.PIP, HelperDomain.MOSS, HelperDomain.WICK),
    )
    private val firstWays = HelperDomain.entries.map { WayDomain.of(it).first() }.toSet()
    private val otherWays = HelperDomain.entries.map { WayDomain.of(it).last() }.toSet()

    @Test
    fun everyLevelIsWonByEverybodyWhicheverWayTheyGo() {
        for (level in LevelDomain.entries) {
            for (ways in listOf(firstWays, otherWays)) {
                for (seed in 1..2) {
                    val result = played(level, team = all, ways = ways, seed = seed)
                    assertTrue(result.won, "$level is lost with $ways")
                }
            }
        }
    }

    @Test
    fun everyLevelIsWonByVeryDifferentTeams() {
        for (level in LevelDomain.entries) {
            val winners = teams.filterValues { team ->
                played(level = level, team = team, ways = otherWays).won
            }
            assertTrue(winners.size >= 4, "$level is only won by ${winners.keys}")
        }
    }

    @Test
    fun nobodyDoesItAllAlone() {
        for (helper in all) {
            val lost = listOf(firstWays, otherWays).flatMap { ways ->
                LevelDomain.entries.filter { level ->
                    !played(level = level, team = listOf(helper), ways = ways).won
                }
            }
            assertTrue(lost.isNotEmpty(), "$helper alone wins everything")
        }
        val threeStars = LevelDomain.entries.count { level ->
            played(level = level, team = listOf(HelperDomain.MOSS), ways = firstWays).stars == 3
        }
        assertTrue(threeStars < LevelDomain.entries.size)
    }

    @Test
    fun levelsLastThreeToFiveMinutes() {
        for (level in LevelDomain.entries) {
            val minutes = played(level = level, team = all, ways = firstWays).seconds / 60
            assertTrue(minutes in 3f..5f, "$level lasts $minutes minutes")
        }
    }

    @Test
    fun theFirstLevelForgivesAnythingAndLaterOnesDoNot() {
        val seeds = 1..12
        assertEquals(seeds.count(), seeds.count { careless(LevelDomain.UNDER_THE_TABLE, it) })
        assertTrue(seeds.count { careless(LevelDomain.THE_PILLOW, it) } < seeds.count())
        for (level in LevelDomain.entries.drop(8)) {
            assertEquals(0, seeds.count { careless(level, it) }, "$level")
        }
    }

    @Test
    fun everyWayIsWorthItsPriceAndNoneIsWorthEverything() {
        val without = heldBy { team, _ -> team }
        val scores = WayDomain.entries.associateWith { way ->
            heldBy { team, _ ->
                val goes = team.first { it.helper == way.helper }
                team.map { if (it == goes) it.copy(way = way) else it }
            }
        }
        for ((way, score) in scores) {
            val another = heldBy { team, spot ->
                team + BuiltDomain(spot = spot, helper = way.helper, level = 3)
            }
            assertTrue(score > without * 1.05f, "$way holds $score and nothing holds $without")
            // Going a way costs less than somebody new who learns everything.
            assertTrue(score > another, "$way holds $score and one more ${way.helper} $another")
        }
        assertTrue(scores.values.max() < scores.values.min() * 1.35f, "$scores")
    }

    @Test
    fun theStairsAlwaysEnd() {
        for (team in teams.values) {
            val battle = battle(place = PlaceDomain.Stairs, seed = 3, rank = NestTuning.HIGHEST_RANK)
            val bot = NestBot(battle = battle, team = team, ways = otherWays)
            NestBot.play(battle, look = bot::onLook)

            val result = assertNotNull(battle.over, "Still going after an hour")
            assertTrue(result.wavesHeld in 20..60, "$team held ${result.wavesHeld}")
        }
    }

    @Test
    fun callingEveryWaveAtOnceHoldsNoMoreOfThem() {
        val battle = battle(place = PlaceDomain.Stairs, seed = 3)
        repeat(100) { battle.onNextWave() }
        NestBot.play(battle) {}

        assertEquals(0, assertNotNull(battle.over).wavesHeld)
    }

    @Test
    fun nothingEverStandsStillForGood() {
        val sticky = listOf(
            WayDomain.DOORSTOP,
            WayDomain.NIGHT_LIGHT,
            WayDomain.WHIRL,
            WayDomain.PRESSURE,
            WayDomain.DOORSTOP,
        ).mapIndexed { spot, way ->
            BuiltDomain(spot = spot, helper = way.helper, level = 3, way = way)
        }
        for (level in LevelDomain.entries) {
            val battle = battle(
                place = PlaceDomain.Level(level),
                seed = 5,
                run = run(place = PlaceDomain.Level(level), built = sticky),
            )
            battle.onNextWave()
            NestBot.play(battle) {
                for (foe in battle.foes) assertTrue(foe.age < 200, "$level: ${foe.dust} hangs on")
            }
            assertNotNull(battle.over)
        }
    }

    @Test
    fun manyRoundsOfAnythingAtAllEndWell() {
        repeat(60) { seed ->
            val dice = Dice(seed = seed)
            val place = if (dice.chance(0.2f)) {
                PlaceDomain.Stairs
            } else {
                PlaceDomain.Level(dice.pick(LevelDomain.entries))
            }
            val battle = battle(place = place, seed = seed)
            NestBot.play(battle) { anything(battle = battle, dice = dice) }

            assertNotNull(battle.over)
            assertTrue(battle.buttons >= 0 && battle.lives in 0..NestTuning.LIVES)
        }
    }

    private fun anything(battle: NestBattle, dice: Dice) {
        val spot = dice.below(battle.map.spots.size)
        when (dice.below(12)) {
            0, 1 -> battle.onBuild(spot = spot, helper = dice.pick(all))
            2, 3 -> battle.onLevelUp(spot)
            4, 5 -> battle.onWay(spot = spot, way = dice.pick(WayDomain.entries))
            6 -> if (dice.chance(0.1f)) battle.onSell(spot)
            7 -> battle.onPower(
                power = dice.pick(PowerDomain.entries),
                at = battle.map.routes.first().at(dice.between(from = 0f, to = 900f)),
            )
            8 -> if (dice.chance(0.2f)) battle.onNextWave()
            9 -> battle.onWoken(spot)
            else -> if (battle.wavesCome == 0) battle.onNextWave()
        }
    }

    private fun played(
        level: LevelDomain,
        team: List<HelperDomain>,
        ways: Set<WayDomain>,
        seed: Int = 1,
    ): NestResult {
        val battle = battle(place = PlaceDomain.Level(level), seed = seed)
        // Somebody who has not joined yet is left out.
        val here = team.filter { it in battle.allowedHelpers }
        if (here.isEmpty()) return NestResult(won = true, stars = 0, wavesHeld = 0, seconds = 0f)
        val bot = NestBot(battle = battle, team = here, ways = ways)
        NestBot.play(battle, look = bot::onLook)
        return assertNotNull(battle.over)
    }

    private fun careless(level: LevelDomain, seed: Int): Boolean {
        val battle = battle(place = PlaceDomain.Level(level), seed = seed)
        val bot = CarelessBot(battle = battle, dice = Dice(seed = seed + 50))
        NestBot.play(battle, look = bot::onLook)
        return assertNotNull(battle.over).won
    }

    // How far four helpers get in the later levels when nobody else ever comes. More is better.
    private fun heldBy(built: (team: List<BuiltDomain>, spot: Int) -> List<BuiltDomain>): Int =
        LevelDomain.entries.drop(3).sumOf { level ->
            val place = PlaceDomain.Level(level)
            val map = NestMaps.of(place)
            val best = map.spots.indices.sortedByDescending { spot ->
                map.routes.sumOf { route ->
                    (0..(route.length / 12).toInt()).count { step ->
                        route.at(step * 12f).distanceTo(map.spots[spot]) <= 95
                    }
                }
            }
            listOf(all, all.reversed()).sumOf { order ->
                val team = order.mapIndexed { index, helper ->
                    BuiltDomain(spot = best[index], helper = helper, level = 3)
                }
                val battle = battle(
                    place = place,
                    seed = 4,
                    run = run(place = place, built = built(team, best[4])),
                )
                battle.onNextWave()
                NestBot.play(battle) {}
                assertNotNull(battle.over).wavesHeld * 3 + battle.lives
            }
        }

    private fun battle(
        place: PlaceDomain,
        seed: Int,
        rank: Int = 0,
        run: NestRunDomain? = null,
    ): NestBattle {
        // As far as somebody is who plays this for the first time.
        val won = when (place) {
            is PlaceDomain.Level -> if (run == null) place.level.ordinal else 12
            is PlaceDomain.Stairs -> LevelDomain.entries.size
        }
        return NestBattle(
            place = place,
            progress = NestProgressDomain(
                stars = LevelDomain.entries.take(won).associateWith { 3 },
                upgrades = UpgradeDomain.entries.associateWith { rank },
            ),
            dice = Dice(seed = seed),
            run = run,
        )
    }

    private fun run(place: PlaceDomain, built: List<BuiltDomain>) = NestRunDomain(
        place = place,
        wavesCome = 1,
        lives = NestTuning.LIVES,
        buttons = 0,
        built = built,
    )
}
