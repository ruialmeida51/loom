package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.StairsBot.Skill
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext

private const val LUCKY = 7_919

/**
 * What the numbers in [StairsTuning] come to, over climbs with every hero. The bots are not as
 * clever as somebody who plans ahead, so the bounds leave room on both sides.
 */
class StairsBalanceTest {

    @Test
    fun whoeverPlaysCarelesslyGetsHalfWayUpTheHouse() = runTest {
        val climbs = climbs(skill = Skill.CARELESS, each = 25)

        val middle = climbs.map { it.climbed }.sorted()[climbs.size / 2]
        assertTrue(middle in 5..10, "Half of them got past stair $middle")
        assertTrue(climbs.count { it.endless } * 20 < climbs.size)
    }

    @Test
    fun somebodySensibleReachesTheTopAboutTwiceInFive() = runTest(timeout = 5.minutes) {
        val climbs = climbs(skill = Skill.SENSIBLE, each = 25)

        // Over 480 climbs it was 42, and this few can be ten off by luck alone.
        assertWins(climbs = climbs, percent = 32..54)
    }

    @Test
    fun somebodyStrongReachesTheTopMoreOftenThanNot() = runTest(timeout = 5.minutes) {
        val climbs = climbs(skill = Skill.STRONG, each = 12)

        // Over 480 climbs it was 56.
        assertWins(climbs = climbs, percent = 41..71)
        val won = climbs.filter { it.endless }
        // A hand takes about fifteen seconds with its thinking, so this is ten to fifteen minutes.
        val hands = won.sumOf { it.handsPlayed } / won.size
        assertTrue(hands in 38..60, "A whole climb took $hands hands")
        // No charm is so good that nobody gets up without it.
        val counts = won.flatMap { climb -> climb.charms.map { it.charm } }
            .groupingBy { it }
            .eachCount()
        val favourite = counts.maxBy { it.value }
        assertTrue(favourite.value * 4 < won.size * 3, "$favourite of ${won.size}")
        assertTrue(counts.size > 25, "Only ${counts.size} charms were ever any use")
    }

    private fun assertWins(climbs: List<ClimbDomain>, percent: IntRange) {
        val won = climbs.count { it.endless } * 100 / climbs.size
        assertTrue(won in percent, "$won% reached the top")
    }

    private suspend fun climbs(skill: Skill, each: Int): List<ClimbDomain> =
        withContext(Dispatchers.Default) {
            HeroDomain.entries.flatMap { hero -> (1..each).map { hero to it * LUCKY } }
                .map { (hero, seed) -> async { climb(hero = hero, seed = seed, skill = skill) } }
                .awaitAll()
        }

    // Until the attic, where every climb is won.
    private fun climb(hero: HeroDomain, seed: Int, skill: Skill): ClimbDomain {
        val stairs = StairsClimb(
            record = StairsRecordDomain(),
            climb = newClimb(hero = hero, seed = seed),
        )
        StairsBot(stairs = stairs, skill = skill).play { it.climb.endless }
        return stairs.climb
    }
}
