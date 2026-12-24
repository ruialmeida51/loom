package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsBot
import com.eyther.lumbridge.games.upstairs.domain.StairsBot.Skill
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartDailyClimbUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class RecordsTest {

    private val day = LocalDate(year = 2026, month = 12, day = 24)

    @Test
    fun aFirstClimbHasMossAndPlentyOfCharms() {
        val record = StairsRecordDomain()

        assertEquals(listOf(HeroDomain.MOSS), HeroDomain.entries.filter(record::has))
        assertTrue(CharmDomain.entries.size - record.locked.size >= 45)
    }

    @Test
    fun whatIsDoneUnlocksSomethingOnce() {
        val nearly = StairsRecordDomain().plus(goal = GoalDomain.CHARMS_SOLD, amount = 9)
        assertFalse(UnlockDomain.JUMBLE_SALE in nearly.withUnlocks().unlocked)

        val done = nearly.plus(GoalDomain.CHARMS_SOLD).withUnlocks()

        assertEquals(setOf(UnlockDomain.JUMBLE_SALE), done.unlocked)
        assertEquals(1f, done.progress(UnlockDomain.JUMBLE_SALE))
        assertEquals(0.9f, nearly.progress(UnlockDomain.JUMBLE_SALE))
        assertFalse(CharmDomain.JUMBLE_SALE in done.locked)
    }

    @Test
    fun aClimbIsRememberedByTheStairsBehindIt() {
        val stairs = StairsClimb(
            record = StairsRecordDomain(best = 3),
            climb = newClimb(hero = HeroDomain.MOSS, seed = 7919),
        )
        StairsBot(stairs = stairs, skill = Skill.CARELESS).play()

        assertEquals(maxOf(3, stairs.climb.climbed), stairs.record.best)
        assertEquals(stairs.climb.bestHand, stairs.record.bestHand)
        assertEquals(stairs.climb.handsPlayed, stairs.record.done(GoalDomain.HANDS))
        assertEquals(1, stairs.record.done(GoalDomain.CLIMBS))
    }

    @Test
    fun todaysStairsAreTheSameForEverybodyAtHome() {
        val start = StartDailyClimbUseCase()

        assertEquals(start(day), start(day))
        assertEquals(StartDailyClimbUseCase()(day), start(day))
        assertTrue(start(day).locked.isEmpty())
        val week = (0..3).map { start.heroOf(day.plus(DatePeriod(days = it))) }
        assertEquals(HeroDomain.entries.toSet(), week.toSet())
    }

    @Test
    fun theBestOfTheDayIsKeptForThatDay() {
        val climb = newClimb(hero = HeroDomain.MOSS, seed = 1, day = day)
        val first = StairsRecordDomain().reached(climb.copy(climbed = 9))
        val second = first.reached(climb.copy(climbed = 4))

        assertEquals(9, second.daily?.stairs)
        val next = second.reached(climb.copy(climbed = 2, day = day.plus(DatePeriod(days = 1))))
        assertEquals(2, next.daily?.stairs)
        assertEquals(9, next.best)
    }
}
