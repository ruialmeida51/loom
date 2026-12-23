package com.eyther.lumbridge.features.savings.domain

import com.eyther.lumbridge.features.savings.domain.errors.SavingsError
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class SavingsGoalDomainTest {
    private val today = LocalDate(year = 2026, month = 12, day = 23)

    @Test
    fun theMonthlyPlanCoversWhatIsLeftInWholeUnits() {
        val goal = goal(target = 4_000_00, month = LocalDate(2027, 10, 1), entry(1_240_00))

        assertEquals(276_00, goal.monthlyMinor(today = today))
        assertEquals(138_00, SavingsGoalDomain.shareMinor(monthlyMinor = 276_00, people = 2))
        // Always rounded up: rounding down would leave the home a little short at the end.
        assertEquals(92_00, SavingsGoalDomain.shareMinor(monthlyMinor = 275_01, people = 3))
    }

    @Test
    fun aMonthThatIsHereOrGoneAsksForEverythingNow() {
        val late = goal(target = 100_00, month = LocalDate(2026, 11, 1), entry(40_00))

        assertEquals(60_00, late.monthlyMinor(today = today))
    }

    @Test
    fun thereIsNoPlanWithoutAnAmountAMonthOrAnythingLeft() {
        val month = LocalDate(2027, 1, 1)

        assertNull(goal(target = null, month = month).monthlyMinor(today = today))
        assertNull(goal(target = 100_00, month = null).monthlyMinor(today = today))
        assertNull(goal(100_00, month, entry(100_00)).monthlyMinor(today = today))
    }

    @Test
    fun takingMoneyBackMovesTheDayItWasReached() {
        val goal = goal(
            target = 100_00,
            month = null,
            entry(30_00, day = 20),
            entry(-30_00, day = 10),
            entry(100_00, day = 5),
        )

        assertTrue(goal.reached)
        assertEquals(LocalDate(2026, 12, 20), goal.reachedOn)
    }

    @Test
    fun moneyMovedOnOneDayCountsInTheOrderItHappened() {
        val goal = goal(
            target = 100_00,
            month = null,
            entry(100_00, day = 20),
            entry(-100_00, day = 20),
            entry(100_00, day = 5),
        )

        assertEquals(LocalDate(2026, 12, 20), goal.reachedOn)
    }

    @Test
    fun aGoalIsLateOnlyOnceItsMonthIsOver() {
        val goal = goal(target = 100_00, month = LocalDate(2026, 12, 1))

        assertFalse(goal.isOverdue(today = today))
        val nextMonth = LocalDate(2027, 1, 1)
        assertTrue(goal.isOverdue(today = nextMonth))
        assertFalse(goal.copy(targetMonth = null).isOverdue(today = nextMonth))
        assertFalse(goal.copy(targetMinor = null).isOverdue(today = nextMonth))
    }

    @Test
    fun aGoalThatFellShortAgainIsNotReached() {
        val goal = goal(target = 100_00, month = null, entry(-1_00, day = 9), entry(100_00, day = 5))

        assertFalse(goal.reached)
        assertNull(goal.reachedOn)
        assertEquals(1_00, goal.remainingMinor)
    }

    @Test
    fun peopleAreListedByWhatTheyPutInWithoutWhoeverTookItAllBack() {
        val goal = goal(
            target = null,
            month = null,
            entry(10_00, who = "sam"),
            entry(50_00, who = "alex"),
            entry(20_00, who = "you"),
            entry(-10_00, who = "sam"),
        )

        assertEquals(listOf("alex" to 50_00L, "you" to 20_00L), goal.savedByMember())
    }

    @Test
    fun aGoalNeedsANameAndAnyAmountMustBePositive() {
        val goal = goal(target = null, month = null)

        assertFailsWith<SavingsError.NameMissing> { goal.copy(name = " ").validated() }
        assertFailsWith<SavingsError.InvalidAmount> { goal.copy(targetMinor = 0).validated() }
        assertEquals("Japan", goal.copy(name = " Japan ").validated().name)
    }

    private fun goal(target: Long?, month: LocalDate?, vararg entries: SavingsEntryDomain) =
        SavingsGoalDomain(
            id = "goal",
            name = "Japan",
            targetMinor = target,
            targetMonth = month,
            entries = entries.toList(),
        )

    private fun entry(minor: Long, who: String = "you", day: Int = 1) =
        SavingsEntryDomain(
            id = "$who-$minor-$day",
            goalId = "goal",
            memberId = who,
            amountMinor = minor,
            note = "",
            happenedOn = LocalDate(year = 2026, month = 12, day = day),
        )
}
