package com.eyther.lumbridge.games.sockmatch.domain

import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import com.eyther.lumbridge.games.sockmatch.domain.wash.SockWash
import kotlin.test.Test
import kotlin.test.assertTrue

/** A bot does the washing, so a change to a number that could get a pile stuck fails here. */
class SockBalanceTest {

    @Test
    fun everyWashFinishesHoweverYouTap() {
        val washes = List(200) { index ->
            newWash(number = NoLimit[index % NoLimit.size], seed = index)
        }
        val bots = washes.map { wash -> SockBot(wash = wash, careful = false) }

        bots.forEach { it.play(taps = 400) }

        val fullLines = bots.sumOf { it.wash.wash.fullLines } / bots.size.toFloat()
        println("Random taps: $fullLines full lines a wash, chair ${bots.maxOf { it.mostOnChair }}")
        assertTrue(bots.all { it.wash.wash.finished }, "A wash did not finish")
    }

    @Test
    fun payingAttentionKeepsTheChairNearlyEmpty() {
        for (number in listOf(1, 4, 8, 20)) {
            val bots = List(40) { seed ->
                SockBot(wash = newWash(number = number, seed = seed * 991), careful = true)
            }

            bots.forEach { it.play(taps = 400) }

            val fullLines = bots.sumOf { it.wash.wash.fullLines } / bots.size.toFloat()
            val points = bots.sumOf { it.wash.wash.points } / bots.size
            assertTrue(bots.all { it.wash.wash.finished }, "Wash $number did not finish")
            println("Wash $number: $fullLines full lines, $points points")
            assertTrue(fullLines < 6, "Wash $number filled the line $fullLines times")
        }
    }

    @Test
    fun aShortLineTakesAFewTries() {
        for (number in listOf(3, 6, 9, 12, 15, 18, 24, 30)) {
            val bots = List(60) { seed ->
                SockBot(wash = newWash(number = number, seed = seed * 991), careful = true)
            }
            bots.forEach { it.play(taps = 400) }
            val won = bots.count { it.wash.wash.finished } / bots.size.toFloat()
            println("Short line $number: $won of them won")
            assertTrue(bots.all { it.wash.wash.finished || it.wash.wash.lost }, "$number got stuck")
            assertTrue(won in 0.3f..1f, "Wash $number: $won")
        }
    }

    @Test
    fun theEndlessPileNeverGetsStuckOrOutOfHand() {
        val bot = SockBot(wash = newWash(number = 9, seed = 5, endless = true), careful = true)

        bot.play(taps = 20_000)

        val wash = bot.wash.wash
        println("Endless: ${wash.folds} folds, ${wash.fullLines} full lines, " +
            "${bot.mostInPile} socks at most, ${bot.mostOnChair} on the chair")
        assertTrue(wash.folds > 6_000, "Stuck after ${wash.folds} folds")
        assertTrue(bot.mostInPile < 60, "The pile grew to ${bot.mostInPile}")
        assertTrue(bot.mostOnChair < 16, "The chair held ${bot.mostOnChair}")
    }

    private companion object {
        val NoLimit = (1..40).filter { it % SockTuning.LIMITED_EVERY != 0 }
    }

    private fun newWash(number: Int, seed: Int, endless: Boolean = false) =
        SockWash(WashDomain(number = number, endless = endless, seed = seed))
}
