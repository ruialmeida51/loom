package com.eyther.lumbridge.games.buttonbox.domain

import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDrawers
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxPlay
import com.eyther.lumbridge.games.buttonbox.domain.play.findMatches
import com.eyther.lumbridge.games.buttonbox.domain.play.findMoves
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val DRAWERS = 40
private const val EVENINGS = 5
private const val TRIES = 20

class BoxBalanceTest {
    @Test
    fun everyDrawerCanBeFinishedAndCarefulPlayEarnsItsSpools() {
        var spools = 0
        var together = 0
        val ratios = mutableListOf<Float>()
        for (number in 1..DRAWERS) {
            val rounds = List(EVENINGS) { evening ->
                BoxBot.play(BoxDrawers.open(number = number, luck = evening), careful = true)
            }
            assertTrue(rounds.all { it.finished }, "Drawer $number never ends")
            spools += rounds.sumOf { it.spools }
            together += rounds.size
            ratios += rounds.map { it.swaps / checkNotNull(it.drawer).par.toFloat() }
            println("$number par ${rounds.first().drawer?.par} ${rounds.map { it.swaps }.sorted()}")
        }
        val each = spools / together.toFloat()
        ratios.sort()
        println("careful: $each spools each, ${ratios[ratios.size / 2]} ${ratios.last()}")
        assertTrue(each in 2.3f..2.95f, "Careful play earns $each spools")
    }

    @Test
    fun aLimitedDrawerIsWonMoreOftenThanNotAndNotAlways() {
        val limited = (1..DRAWERS).filter { BoxTuning.isLimited(it) }
        val won = limited.map { number ->
            val limit = checkNotNull(BoxDrawers.drawer(number).limit)
            List(TRIES) { luck ->
                BoxBot.play(BoxDrawers.open(number, luck = luck), careful = true, swaps = limit)
            }.count { it.finished } / TRIES.toFloat()
        }
        println("limited: ${limited.zip(won)}")
        assertTrue(won.all { it >= 0.35f }, "Too tight: ${limited.zip(won)}")
        assertTrue(won.average() in 0.45..0.75, "Won ${won.average()}")
    }

    @Test
    fun swappingAnythingStillFinishes() {
        val rounds = List(DRAWERS) { index ->
            BoxBot.play(BoxDrawers.open(number = index + 1, luck = index), careful = false)
        }
        val spools = rounds.map { it.spools }.average()
        println("careless: ${rounds.map { it.swaps }.sorted()} $spools")
        assertTrue(rounds.all { it.finished })
    }

    @Test
    fun theBottomlessBoxNeverGetsStuck() {
        var round = BoxDrawers.openBottomless(luck = 3)
        val dice = Dice(seed = 3)
        repeat(1_500) {
            round = BoxPlay(round).play(dice.pick(round.board.findMoves())).last().round
            assertTrue(round.board.findMatches().isEmpty())
            assertTrue(round.board.pieces.none { it == null })
        }
        println("bottomless: ${round.jars} jars, ${round.points} points")
        assertTrue(round.jars > 60)
    }

    @Test
    fun theSameSwapsAlwaysPlayOutTheSame() {
        val first = BoxBot.play(BoxDrawers.open(number = 12, luck = 5), careful = false)
        val second = BoxBot.play(BoxDrawers.open(number = 12, luck = 5), careful = false)
        assertEquals(first, second)
    }
}
