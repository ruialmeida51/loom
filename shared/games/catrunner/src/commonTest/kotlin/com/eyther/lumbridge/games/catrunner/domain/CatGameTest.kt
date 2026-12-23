package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.data.local.mapper.toDomain
import com.eyther.lumbridge.games.catrunner.data.local.mapper.toSaved
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.run.CatGame
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CatGameTest {

    @Test
    fun holdingJumpsHigherThanTapping() {
        fun highest(holdSteps: Int): Float {
            val run = RoofRun(seed = 1)
            run.onPress()
            return (1..40).minOf { step ->
                if (step == holdSteps) run.onRelease()
                run.advance(RunTuning.STEP)
                run.cat.y
            }
        }

        assertTrue(highest(holdSteps = 16) < highest(holdSteps = 2) - 40)
    }

    @Test
    fun aRunEndsAfterThreeMistakesAndPaysItsFish() {
        val game = CatGame(CatProgressDomain())
        game.onStarted(seed = 4)
        val run = checkNotNull(game.run)
        repeat(60 * 60) { game.advance(RunTuning.STEP) }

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
            loot = mapOf(LootDomain.URN to 4),
        )

        assertEquals(progress, progress.toSaved().toDomain())
    }
}
