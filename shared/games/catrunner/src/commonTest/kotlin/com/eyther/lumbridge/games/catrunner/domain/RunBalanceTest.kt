package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.domain.run.CatGame
import com.eyther.lumbridge.games.catrunner.domain.run.RoofBuilder
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Bots run, so a change to a number that makes the roofs unfair fails here. */
class RunBalanceTest {

    // It uses no power and no jump in the air, so every stretch can be crossed without them.
    @Test
    fun everyPlaceCanBeCrossedWithSingleJumps() {
        repeat(CAREFUL_WALKS) { seed ->
            val place = PlaceDomain.entries[seed % PlaceDomain.entries.size]
            val walk = CarefulWalk(seed = seed * 131 + 7, place = place)
            while (walk.metres < CAREFUL_METRES) {
                assertTrue(walk.step(), "$place $seed is caught at ${walk.whereItIs()}")
            }
        }

        println("Careful: never caught in ${CAREFUL_WALKS * CAREFUL_METRES} m")
    }

    @Test
    fun peopleGetFurtherAsTheyGetBetter() {
        val clumsy = median(Clumsy)
        val average = median(Average)
        val good = median(Good)
        val best = median(Good, CatProgressDomain(upgrades = Everything))

        println("Median metres: clumsy $clumsy, average $average, good $good, upgraded $best")
        assertTrue(clumsy in 200..500, "Clumsy got $clumsy m")
        assertTrue(average in 550..1_300, "Average got $average m")
        assertTrue(good in 1_500..4_000, "Good got $good m")
        assertTrue(best > good, "Upgrades got $best m")
    }

    @Test
    fun theFirstThingIsBoughtWithinThreeRunsAndTheLastTakesWeeks() {
        val cheapest = UpgradeDomain.entries.minOf { it.prices.first() }
        val runsNeeded = List(PEOPLE) { person ->
            val game = CatGame(CatProgressDomain())
            var runs = 0
            while (game.progress.fish < cheapest) {
                play(game = game, person = Clumsy, seed = person * 50 + runs++)
            }
            runs
        }.sorted()
        val game = CatGame(CatProgressDomain())
        repeat(PEOPLE) { play(game = game, person = Average, seed = it) }
        val perRun = game.progress.fish / PEOPLE
        val everything = UpgradeDomain.entries.sumOf { it.prices.sum() } +
            RunnerDomain.entries.sumOf(RunnerDomain::price) +
            DisguiseDomain.entries.sumOf(DisguiseDomain::price)

        println(
            "First purchase: median run ${runsNeeded[PEOPLE / 2]}, slowest ${runsNeeded.last()}. " +
                "An average run pays $perRun, everything costs $everything",
        )
        assertTrue(runsNeeded[PEOPLE / 2] <= 2)
        assertTrue(runsNeeded.last() <= 3)
        assertTrue(everything / perRun in 100..500)
    }

    @Test
    fun noRunStandsStillOrFails() {
        var longest = 0
        repeat(MANY_RUNS) { seed ->
            val who = listOf(Clumsy, Average, Good)[seed % 3]
            val upgrades = if (seed % 2 == 0) emptyMap() else Everything
            val runner = RunnerDomain.entries[seed % RunnerDomain.entries.size]
            val progress = CatProgressDomain(upgrades = upgrades, runner = runner)
            val place = PlaceDomain.entries[seed % PlaceDomain.entries.size]
            val run = RoofRun(seed = seed, place = place, gear = progress.gear)
            val bot = PersonBot(run = run, seed = seed, misses = who.misses, late = who.late)
            var steps = 0
            var checkedAt = run.cat.x
            while (!run.over && run.counts.metres < CAREFUL_METRES) {
                bot.step()
                run.takeNews()
                if (++steps % STEPS_PER_SECOND != 0) continue
                val moved = run.cat.x - checkedAt
                assertTrue(moved > LEAST_A_SECOND, "Seed $seed moved $moved in a second")
                assertTrue(run.loose.size < MOST_THINGS, "Seed $seed keeps ${run.loose.size}")
                checkedAt = run.cat.x
            }
            longest = maxOf(longest, run.counts.metres)
        }

        println("$MANY_RUNS runs without standing still, the longest $longest m")
    }

    @Test
    fun aPowerComesOftenAndNeverHidesAnything() {
        repeat(CAREFUL_WALKS) { seed ->
            val seen = powersOf(seed)

            assertEquals(PowerDomain.entries.toSet(), seen.take(4).map { it.power }.toSet())
            assertTrue(seen.first().x < 75 * RunTuning.METRE)
            for ((one, next) in seen.zipWithNext()) assertTrue(next.x - one.x > PowerTuning.APART)
            for (power in seen) assertTrue(power.room > LEAST_ROOM, "$power hides something")
        }
    }

    private fun powersOf(seed: Int): List<SeenPower> {
        val place = PlaceDomain.entries[seed % PlaceDomain.entries.size]
        val builder = RoofBuilder(seed = seed, place = place)
        var built = builder.first()
        val seen = mutableListOf<SeenPower>()
        while (built.roof.end < CAREFUL_METRES * RunTuning.METRE) {
            seen += built.loose.mapNotNull { seen(thing = it, roof = built.roof) }
            built = builder.next(built.roof)
        }
        return seen
    }

    private fun seen(thing: LooseThingDomain, roof: RoofDomain): SeenPower? {
        val room = roof.obstacles.minOfOrNull { obstacle ->
            minOf(abs(obstacle.x - thing.x), abs(obstacle.end - thing.x))
        }
        return when (val what = thing.what) {
            is LooseDomain.Power ->
                SeenPower(power = what.power, x = thing.x, room = room ?: Float.MAX_VALUE)
            else -> null
        }
    }

    private fun median(who: Person, progress: CatProgressDomain = CatProgressDomain()): Int =
        List(PEOPLE) { seed ->
            val place = PlaceDomain.entries[seed % PlaceDomain.entries.size]
            val run = RoofRun(seed = seed * 77 + 5, place = place, gear = progress.gear)
            val bot = PersonBot(run = run, seed = seed, misses = who.misses, late = who.late)
            while (!run.over && run.counts.metres < MOST_METRES) bot.step()
            run.counts.metres
        }.sorted()[PEOPLE / 2]

    private fun play(game: CatGame, person: Person, seed: Int) {
        game.onStarted(seed)
        val run = checkNotNull(game.run)
        val bot = PersonBot(run = run, seed = seed, misses = person.misses, late = person.late)
        while (!run.over && run.counts.metres < MOST_METRES) bot.step()
        game.onEnded()
    }

    private class Person(val misses: Float, val late: Float)

    private data class SeenPower(val power: PowerDomain, val x: Float, val room: Float)

    private companion object {
        val Clumsy = Person(misses = 0.12f, late = 0.09f)
        val Average = Person(misses = 0.05f, late = 0.06f)
        val Good = Person(misses = 0.015f, late = 0.035f)
        val Everything = UpgradeDomain.entries.associateWith { it.prices.size }
        const val CAREFUL_WALKS = 100
        const val CAREFUL_METRES = 3_590
        const val PEOPLE = 200
        const val MOST_METRES = 12_000
        const val MANY_RUNS = 3_000
        const val STEPS_PER_SECOND = 120
        const val LEAST_A_SECOND = 60f
        const val MOST_THINGS = 400
        const val LEAST_ROOM = 80f
    }
}
