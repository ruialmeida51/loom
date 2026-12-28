package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.data.local.mapper.toDomain
import com.eyther.lumbridge.games.catrunner.data.local.mapper.toSaved
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LevelBestDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.CatGame
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeGear
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatGameTest {
    @Test
    fun aFinishedLevelOpensTheNextAndPays() {
        val game = CatGame(CatProgressDomain())
        game.onStarted()
        game.playToTheEnd()

        val outcome = checkNotNull(game.outcome)
        assertEquals(2, game.progress.open)
        assertEquals(2, game.progress.level)
        assertEquals(outcome.paid, game.progress.fish)
        assertEquals(1, game.progress.finished)
    }

    @Test
    fun leavingKeepsTheFishAndPaysOnlyOnce() {
        val game = CatGame(CatProgressDomain())
        game.onStarted()
        game.playToTheEnd()
        val fish = game.progress.fish

        assertTrue(game.onLeft())
        assertEquals(fish, game.progress.fish)
        assertFalse(game.onLeft())
    }

    @Test
    fun onlyAnOpenLevelIsPicked() {
        val game = CatGame(CatProgressDomain(open = 3))

        assertTrue(game.onLevel(3))
        assertFalse(game.onLevel(4))
        assertEquals(3, game.progress.level)
    }

    @Test
    fun nothingIsSoldForTooFewFish() {
        val game = CatGame(CatProgressDomain(fish = 160))

        assertFalse(game.onRunner(RunnerDomain.GRANNY))
        assertTrue(game.onUpgrade(UpgradeDomain.MAGNET))
        assertFalse(game.onUpgrade(UpgradeDomain.MAGNET))
        assertEquals(10, game.progress.fish)
        assertTrue(game.progress.gear.magnetSeconds > EscapeGear().magnetSeconds)
    }

    @Test
    fun whatIsBoughtIsNotPaidForAgain() {
        val game = CatGame(CatProgressDomain(fish = 130))

        assertTrue(game.onDisguise(DisguiseDomain.BOW))
        assertTrue(game.onDisguise(DisguiseDomain.BOW))
        assertNull(game.progress.worn)
        assertTrue(game.onDisguise(DisguiseDomain.BOW))
        assertEquals(DisguiseDomain.BOW, game.progress.worn)
        assertEquals(10, game.progress.fish)
    }

    @Test
    fun everythingIsSaved() {
        val progress = CatProgressDomain(
            fish = 12,
            open = 5,
            level = 3,
            bests = mapOf(2 to LevelBestDomain(fish = 90, secrets = 1)),
            disguises = setOf(DisguiseDomain.COSY),
            worn = DisguiseDomain.COSY,
            upgrades = mapOf(UpgradeDomain.POCKETS to 2),
            runners = setOf(RunnerDomain.BLACK_CAT, RunnerDomain.BARON),
            runner = RunnerDomain.BARON,
        )

        assertEquals(progress, progress.toSaved().toDomain())
    }

    // Whoever plays it does not matter here, so nobody hurts this cat.
    private fun CatGame.playToTheEnd() {
        val run = checkNotNull(run)
        run.onPress()
        val end = run.level.lastAwning
        while (run.phase != RunPhaseDomain.HOME) {
            if (run.phase == RunPhaseDomain.RUNNING && run.cat.x < end.x) {
                run.cat.x = end.x + 10
                run.cat.height = end.height + 10
                run.cat.onFeet = false
                run.cat.climbs = null
            }
            advance(FeelTuning.STEP)
        }
    }
}
