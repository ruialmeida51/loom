package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.level.ChasePieces
import com.eyther.lumbridge.games.catrunner.domain.level.ClimbPieces
import com.eyther.lumbridge.games.catrunner.domain.level.DropPieces
import com.eyther.lumbridge.games.catrunner.domain.level.FirstPieces
import com.eyther.lumbridge.games.catrunner.domain.level.HighPieces
import com.eyther.lumbridge.games.catrunner.domain.level.IdeaPieces
import com.eyther.lumbridge.games.catrunner.domain.level.KnownPieces
import com.eyther.lumbridge.games.catrunner.domain.level.LevelBuilder
import com.eyther.lumbridge.games.catrunner.domain.level.LevelPart
import com.eyther.lumbridge.games.catrunner.domain.level.RestPieces
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LevelTest {
    @Test
    fun everyPieceCanBeDoneAtAnySpeed() {
        val pieces = with(FirstPieces) { listOf(tap, hold, slide, gap, dash, slam) } +
            KnownPieces.tiers.flatten() + IdeaPieces.ideas.flatten() + RestPieces.rests +
            RestPieces.secrets + RestPieces.power + ChasePieces.chases + ClimbPieces.climbs +
            HighPieces.highs + DropPieces.drops + DropPieces.under
        for (piece in pieces) {
            for (number in listOf(1, 30)) {
                val level = LevelBuilder(number).build(listOf(LevelPart.Roofs(piece)))
                val name = "Level $number\n" + piece.rows.joinToString("\n")
                check(level = level, name = name)
            }
        }
    }

    @Test
    fun theFirstLevelsCanBeFinishedWithEverySecret() {
        for (number in 1..12) {
            val level = LevelBuilder(number).build()
            check(level = level, name = "Level $number")
            println("Level $number ${(level.edge / level.speed).toInt()} s ${level.fish} fish")
        }
    }

    @Test
    fun aLevelIsTheSameEveryTime() {
        assertEquals(LevelBuilder(number = 7).build(), LevelBuilder(number = 7).build())
    }

    @Test
    fun levelsGetFasterAndNeverRunOut() {
        val levels = listOf(1, 5, 20, 100, 1_000).map { LevelBuilder(it).build() }

        assertEquals(levels, levels.sortedBy(LevelDomain::speed))
        assertTrue(levels.all { it.speed < 160 && it.secrets in 2..8 })
    }

    private fun check(level: LevelDomain, name: String) {
        val explorer = LevelExplorer(level).apply { explore() }
        assertTrue(explorer.finished, "$name\nstops at ${explorer.furthest} of ${level.edge}")
        assertEquals(level.secrets, explorer.secrets.size, "$name\nsecrets")
    }
}
