package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.data.local.LocalCatSaveDataSource
import com.eyther.lumbridge.games.catrunner.data.local.mapper.toDomain
import com.eyther.lumbridge.games.catrunner.data.local.mapper.toSaved
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PerksDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunGearDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.domain.run.CatGame
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class CatGameTest {

    @Test
    fun holdingJumpsHigherThanTapping() {
        fun highest(holdSteps: Int): Float {
            val run = RoofRun(seed = 1)
            run.onPress()
            return (1..80).minOf { step ->
                if (step == holdSteps) run.onRelease()
                run.advance(RunTuning.STEP)
                run.cat.y
            }
        }

        assertTrue(highest(holdSteps = 40) < highest(holdSteps = 5) - 40)
    }

    @Test
    fun aRunEndsAfterThreeMistakesAndPaysItsFish() {
        val game = CatGame(CatProgressDomain())
        game.onStarted(seed = 4)
        val run = checkNotNull(game.run)
        repeat(120 * 60) { game.advance(RunTuning.STEP) }

        assertTrue(run.over)
        val outcome = checkNotNull(game.onEnded())
        val paid = outcome.done.sumOf { (mission, isDone) -> if (isDone) mission.pay else 0 }
        assertEquals(run.counts.fish + paid, game.progress.fish)
        assertEquals(run.counts.metres, game.progress.best)
        assertTrue(outcome.record)
    }

    @Test
    fun aFinishedMissionMakesRoomForAnotherKind() {
        val ready = CatProgressDomain(
            pigeons = 40,
            missions = listOf(
                MissionDomain(MissionKindDomain.PIGEONS),
                MissionDomain(MissionKindDomain.FAR),
                MissionDomain(MissionKindDomain.COMBO),
            ),
            nextMission = MissionKindDomain.SMASH,
        )
        val game = CatGame(ready)
        game.onStarted(seed = 1)

        assertEquals(
            listOf(RunNewsDomain.MissionDone(ready.missions.first())),
            game.advance(RunTuning.STEP),
        )
        game.onEnded()

        assertEquals(MissionKindDomain.SMASH, game.progress.missions.first().kind)
        assertEquals(MissionKindDomain.FISH, game.progress.nextMission)
        assertEquals(1, game.progress.missionsDone)
    }

    @Test
    fun springsGiveAThirdJump() {
        val run = runUntil { it.has(PowerDomain.SPRINGS) && it.cat.onRoof }
        val jumps = List(5) {
            run.onPress()
            run.advance(RunTuning.STEP * 12)
            run.onRelease()
            run.takeNews().count { it is RunNewsDomain.JumpedAgain }
        }

        assertEquals(PowerTuning.SPRING_JUMPS, jumps.sum())
    }

    @Test
    fun aShieldForgivesOneMistake() {
        val run = RoofRun(seed = 3, gear = RunGearDomain(perks = PerksDomain(shielded = true)))
        while (run.has(PowerDomain.SHIELD)) run.advance(RunTuning.STEP)

        assertEquals(1, run.takeNews().count { it is RunNewsDomain.ShieldBurst })
        assertEquals(RunTuning.LIVES, run.lives)
        while (run.lives == RunTuning.LIVES) run.advance(RunTuning.STEP)
        assertEquals(1, run.takeNews().count { it is RunNewsDomain.Hurt })
    }

    @Test
    fun aHeadStartCrossesEverythingWithoutAPress() {
        val levels = mapOf(UpgradeDomain.HEAD_START to UpgradeDomain.HEAD_START.prices.size)
        val gear = RunGearDomain(levels = levels)
        repeat(50) { seed ->
            val run = RoofRun(seed = seed, gear = gear)
            while (run.has(PowerDomain.DASH) || run.counts.metres == 0) {
                run.advance(RunTuning.STEP)
            }

            assertEquals(RunTuning.LIVES, run.lives)
            assertTrue(run.counts.metres >= gear.headStart)
            assertTrue(run.cat.onRoof)
        }
    }

    @Test
    fun aFallCarriesItOnWithoutAJump() {
        val run = RoofRun(seed = 2)
        while (!run.cat.carried) run.advance(RunTuning.STEP)
        while (!run.cat.onRoof) {
            val before = run.cat
            run.advance(RunTuning.STEP)

            assertTrue(run.cat.x - before.x < 4)
            assertTrue(abs(run.cat.y - before.y) < 20)
        }

        assertEquals(RunTuning.LIVES - 1, run.lives)
    }

    @Test
    fun itIsDrawnBetweenTwoSteps() {
        val run = RoofRun(seed = 2)
        run.advance(RunTuning.STEP * 10.5f)

        assertTrue(run.seen.x < run.cat.x)
        assertTrue(run.seen.x > run.cat.x - run.speed * RunTuning.STEP)
    }

    @Test
    fun aPigeonNeverHurts() {
        val run = runUntil { run -> run.roofs.any { roof -> pigeonNear(roof, run.cat.x) } }
        val lives = run.lives
        while (run.takeNews().none { it is RunNewsDomain.PigeonLeft }) run.advance(RunTuning.STEP)

        assertEquals(lives, run.lives)
    }

    @Test
    fun aPlaceOpensOnceYouHaveBeenFarEnough() {
        val near = CatGame(CatProgressDomain(best = PlaceDomain.GARDENS.opensAt - 1))
        val far = CatGame(CatProgressDomain(best = PlaceDomain.GARDENS.opensAt))

        assertFalse(near.onPlace(PlaceDomain.GARDENS))
        assertTrue(far.onPlace(PlaceDomain.GARDENS))
        far.onStarted(seed = 1)

        assertEquals(PlaceDomain.GARDENS, far.run?.place)
    }

    @Test
    fun aMagnetDrawsTheFish() {
        val run = runUntil { run ->
            val fish = nextFish(run)
            run.has(PowerDomain.MAGNET) && fish != null && fish.x - run.cat.x in 60f..150f
        }
        val fish = checkNotNull(nextFish(run))
        val before = fish.x
        run.advance(RunTuning.STEP)

        assertTrue(fish.x < before)
    }

    @Test
    fun gettingAwayPaysAndPaysDoubleWhenClean() {
        val run = RoofRun(seed = 1)
        val bot = PersonBot(run = run, seed = 1, misses = 0f, late = 0f)
        val news = mutableListOf<RunNewsDomain>()
        while (news.none { it is RunNewsDomain.GotAway } && !run.over) {
            bot.step()
            news += run.takeNews()
        }
        val away = news.filterIsInstance<RunNewsDomain.GotAway>().single()
        val began = news.indexOfFirst { it is RunNewsDomain.ChaseBegan }
        val clean = news.drop(began).none { it is RunNewsDomain.Hurt }

        assertEquals(clean, away.clean)
        assertEquals(PlaceTuning.ESCAPE_PAYS * (if (clean) 2 else 1), away.pay)
        assertEquals(1, run.counts.escapes)
        assertEquals(null, run.chase)
    }

    @Test
    fun anUpgradeCostsMoreEachTimeAndMakesThePowerLast() {
        val prices = UpgradeDomain.MAGNET.prices
        val game = CatGame(CatProgressDomain(fish = prices[0] + prices[1]))
        val lasted = game.progress.gear.lasts(PowerDomain.MAGNET)

        assertTrue(game.onUpgrade(UpgradeDomain.MAGNET))
        assertTrue(game.onUpgrade(UpgradeDomain.MAGNET))
        assertFalse(game.onUpgrade(UpgradeDomain.MAGNET))

        assertEquals(0, game.progress.fish)
        assertEquals(2, game.progress.upgrades[UpgradeDomain.MAGNET])
        assertTrue(game.progress.gear.lasts(PowerDomain.MAGNET) > lasted)
    }

    @Test
    fun anUpgradeEnds() {
        val game = CatGame(CatProgressDomain(fish = 1_000_000))
        val bought = generateSequence { game.onUpgrade(UpgradeDomain.DASH) }.takeWhile { it }

        assertEquals(UpgradeDomain.DASH.prices.size, bought.count())
        assertEquals(null, game.progress.priceOf(UpgradeDomain.DASH))
    }

    @Test
    fun aRunnerIsPaidForOnceAndSentOutForNothing() {
        val game = CatGame(CatProgressDomain(fish = RunnerDomain.MARMALADE.price + 5))

        assertTrue(game.onRunner(RunnerDomain.MARMALADE))
        assertFalse(game.onRunner(RunnerDomain.BARON))
        assertTrue(game.onRunner(RunnerDomain.BLACK_CAT))
        assertTrue(game.onRunner(RunnerDomain.MARMALADE))

        assertEquals(5, game.progress.fish)
        assertEquals(RunnerDomain.MARMALADE, game.progress.runner)
    }

    @Test
    fun aDisguiseIsPaidForOnce() {
        val game = CatGame(CatProgressDomain(fish = 130))

        assertTrue(game.onDisguise(DisguiseDomain.BOW))
        assertFalse(game.onDisguise(DisguiseDomain.CROWN))
        assertTrue(game.onDisguise(DisguiseDomain.BOW))

        assertEquals(10, game.progress.fish)
        assertEquals(null, game.progress.worn)
        assertEquals(setOf(DisguiseDomain.BOW), game.progress.disguises)
    }

    @Test
    fun theProgressIsTheSameAfterASave() {
        val progress = CatProgressDomain(
            fish = 12,
            best = 655,
            pigeons = 3,
            missions = MissionKindDomain.entries.drop(2).take(3).map { MissionDomain(it, 2) },
            nextMission = MissionKindDomain.COMBO,
            disguises = setOf(DisguiseDomain.WITCH),
            worn = DisguiseDomain.WITCH,
            upgrades = mapOf(UpgradeDomain.DASH to 3),
            runners = setOf(RunnerDomain.BLACK_CAT, RunnerDomain.SAUSAGE),
            runner = RunnerDomain.SAUSAGE,
            place = PlaceDomain.MARKET,
            loot = mapOf(LootDomain.URN to 4),
        )

        assertEquals(progress, progress.toSaved().toDomain())
    }

    // Written by the version before there was a shop.
    @Test
    fun anOldSaveKeepsEverything() = runTest {
        val old = """
            {"fish":386,"best":1204,"runs":41,"pigeons":17,"missions":[
            {"kind":"FAR","level":3},{"kind":"CLOSE","level":1},{"kind":"COMBO","level":1}],
            "nextMission":"PIGEONS","missionsDone":9,"disguises":["BOW","CROWN"],"worn":"CROWN",
            "loot":{"VASE":22,"URN":7}}
        """.trimIndent()
        val progress = checkNotNull(LocalCatSaveDataSource(SavedGame(old)).getSave())

        assertEquals(386, progress.fish)
        assertEquals(1_204, progress.best)
        assertEquals(41, progress.runs)
        assertEquals(9, progress.missionsDone)
        assertEquals(MissionDomain(MissionKindDomain.FAR, 3), progress.missions.first())
        assertEquals(setOf(DisguiseDomain.BOW, DisguiseDomain.CROWN), progress.disguises)
        assertEquals(DisguiseDomain.CROWN, progress.worn)
        assertEquals(mapOf(LootDomain.VASE to 22, LootDomain.URN to 7), progress.loot)
        assertEquals(setOf(RunnerDomain.BLACK_CAT), progress.runners)
        assertEquals(RunnerDomain.BLACK_CAT, progress.runner)
        assertEquals(emptyMap(), progress.upgrades)
    }

    private fun pigeonNear(roof: RoofDomain, x: Float): Boolean = roof.obstacles.any {
        it.kind == ObstacleKindDomain.PIGEON && it.x - x in 20f..60f
    }

    private fun nextFish(run: RoofRun): LooseThingDomain? = run.loose
        .filter { it.what is LooseDomain.Fish && it.x > run.cat.x + 60 }
        .minByOrNull { it.x }

    // Somebody who never forgets runs until it is so.
    private fun runUntil(isSo: (run: RoofRun) -> Boolean): RoofRun {
        for (seed in 1..100) {
            val run = RoofRun(seed = seed)
            val bot = PersonBot(run = run, seed = seed, misses = 0f, late = 0f)
            while (!run.over && run.counts.metres < 1_000) {
                bot.step()
                run.takeNews()
                if (isSo(run)) return run.also { it.onRelease() }
            }
        }
        error("It never happens")
    }

    private class SavedGame(private val value: String) : GameSaveDataSource {
        override suspend fun load(key: String): String = value

        override suspend fun save(key: String, value: String?) = Unit
    }
}
