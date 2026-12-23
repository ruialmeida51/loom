package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A bot plays whole evenings, so a change to a number that spoils the pace fails here. */
class NestBalanceTest {

    @Test
    fun theStoryTakesHalfAnHourOrSoHoweverYouPlay() {
        for (secondTricks in listOf(false, true)) {
            val bot = NestBot(battle = newBattle(), secondTricks = secondTricks)

            bot.play(minutes = 120) { it.progress.finished }

            val minutes = bot.seconds / 60
            println("Story, second tricks $secondTricks: $minutes min, ${bot.losses} lost")
            assertTrue(bot.battle.progress.finished, "Never finished")
            assertTrue(minutes in 18f..50f, "Took $minutes minutes")
        }
    }

    @Test
    fun lookingInOnceAMinuteStillFinishesTheStory() {
        val bot = NestBot(battle = newBattle(), everySeconds = 60f)

        bot.play(minutes = 120) { it.progress.finished }

        println("Once a minute: ${bot.seconds / 60} min, ${bot.losses} lost")
        assertTrue(bot.battle.progress.finished)
    }

    @Test
    fun leftAloneItCarriesOnButNeverFinishes() {
        val bot = NestBot(battle = newBattle(), attentiveSeconds = 180f)

        bot.play(minutes = 60)

        assertFalse(bot.battle.progress.finished)
        assertTrue(bot.battle.progress.buttons > 1_000)
    }

    @Test
    fun theStairsKeepGoingUpButSlower() {
        val bot = NestBot(battle = newBattle())
        bot.play(minutes = 120) { it.progress.finished }
        bot.battle.onClimb(climbing = true)

        bot.play(minutes = 10)
        val early = bot.battle.progress.climb?.best ?: 0
        bot.play(minutes = 50)
        val late = bot.battle.progress.climb?.best ?: 0

        println("Stairs: floor $early after 10 min, $late after an hour, ${bot.losses} lost")
        assertTrue(early in 5..30, "Floor $early after ten minutes")
        assertTrue(late > early + 5, "Stuck at floor $late")
    }

    @Test
    fun aSpringCleanIsHarderAndCanBeFinishedToo() {
        val bot = NestBot(battle = newBattle())
        bot.play(minutes = 120) { it.progress.finished }
        bot.battle.onSpringClean(TwistDomain.WINDY)
        val before = bot.seconds

        bot.play(minutes = 120) { it.progress.finished }

        println("Spring clean: ${(bot.seconds - before) / 60} min")
        assertTrue(bot.battle.progress.finished)
        assertEquals(1, bot.battle.progress.springCleans)
    }

    private fun newBattle() = NestBattle(progress = NestProgressDomain(), dice = Dice(seed = 7))
}
