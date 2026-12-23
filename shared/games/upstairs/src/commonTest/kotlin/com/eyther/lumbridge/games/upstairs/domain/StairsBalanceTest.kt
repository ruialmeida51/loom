package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import kotlin.test.Test
import kotlin.test.assertTrue

/** A bot climbs hundreds of times, so a change to a number that spoils a hero fails here. */
class StairsBalanceTest {

    @Test
    fun aboutHalfOfTheClimbsAreWonWithEveryHero() {
        for (hero in HeroDomain.entries) {
            val bots = climbs(hero = hero, creaks = 0)
            val won = bots.count { it.climb.record.wins > 0 } * 100 / CLIMBS
            val stairs = bots.map { it.climb.climb.stairs }.sorted()

            println(
                "$hero: $won% won, median ${stairs[CLIMBS / 2]} stairs, best ${stairs.last()}, " +
                    "hardest hit ${bots.maxOf { it.climb.record.hardestHit }}",
            )
            assertTrue(won in 33..62, "$hero won $won%")
            assertTrue(stairs[CLIMBS / 2] >= 8, "$hero stopped at ${stairs[CLIMBS / 2]}")
            assertTrue(stairs.last() < 60, "$hero climbed ${stairs.last()} and may never stop")
            assertTrue(bots.none(StairsBot::stuck))
        }
    }

    @Test
    fun everyHarderSettingCanStillBeWon() {
        var before = 100
        for (creaks in listOf(1, 3, 5)) {
            val bots = HeroDomain.entries.flatMap { climbs(hero = it, creaks = creaks) }
            val won = bots.count { it.climb.record.wins > 0 } * 100 / bots.size

            println("$creaks creaks: $won% won")
            assertTrue(won in 5..before, "$won% won with $creaks creaks")
            before = won
        }
    }

    private fun climbs(hero: HeroDomain, creaks: Int): List<StairsBot> = List(CLIMBS) { climb ->
        val bot = StairsBot(
            climb = StairsClimb(
                record = StairsRecordDomain(
                    creaks = creaks,
                    unlocked = setOf(UnlockDomain.PIP, UnlockDomain.WICK, UnlockDomain.BRAM),
                ),
                climb = newClimb(
                    hero = hero,
                    creaks = creaks,
                    seed = 1_000 + climb * 77,
                    day = null,
                ),
            ),
        )
        bot.play()
        bot
    }

    private companion object {
        const val CLIMBS = 200
    }
}
