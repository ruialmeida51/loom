package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.playedFirst
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SneakingTest {

    @Test
    fun everyWayAroundAStairLeadsSomewhere() {
        val found = mutableSetOf<ShortcutDomain>()
        for (seed in 1..200) {
            val before = newClimb(hero = HeroDomain.MOSS, seed = seed)
            val shortcut = checkNotNull(before.shortcut(before.here))
            val after = before.sneakedPast()
            found += shortcut
            assertEquals(before.stair + 1, after.stair)
            assertEquals(1, after.sneaks)
            assertEquals(shortcut.waits, shortcut in after.waiting)
            val page = after.page
            val parcel = if (page is StairsPageDomain.Parcel) page.parcel.kind else null
            assertEquals(shortcut.parcel, parcel)
            when (shortcut) {
                ShortcutDomain.BUTTONS -> assertEquals(before.buttons + 6, after.buttons)
                ShortcutDomain.QUICK_FEET -> assertEquals(before.buttons + 5, after.buttons)
                ShortcutDomain.CHARM -> assertEquals(1, after.charms.size)
                ShortcutDomain.PRACTICE -> assertEquals(3, after.level(HandKindDomain.PAIR))
                ShortcutDomain.TREATS -> assertEquals(2, after.treats.size)
                ShortcutDomain.OTHER_RULE ->
                    assertNotEquals(before.floor().last().rule, after.floor().last().rule)
                else -> Unit
            }
        }
        assertEquals(ShortcutDomain.entries.toSet(), found)
    }

    @Test
    fun whatIsFoundWorksWhenItsMomentComes() {
        fun waiting(shortcut: ShortcutDomain) =
            newClimb(hero = HeroDomain.MOSS, seed = 3).copy(waiting = listOf(shortcut))
        val free = waiting(ShortcutDomain.FREE_TABLE).atShop()
        assertTrue(checkNotNull(free.shop).charms.all { free.price(it) == 0 })
        assertTrue(free.waiting.isEmpty())
        assertTrue(free.copy(buttons = 9).lookedAgain().treatPrice > 0)
        assertEquals(0, waiting(ShortcutDomain.FREE_LOOK).atShop().lookPrice)
        val finished = waiting(ShortcutDomain.FINISHED_CHARM).atShop()
        assertNotNull(checkNotNull(finished.shop).charms.first().finish)
        assertEquals(2, waiting(ShortcutDomain.MORE_ALTERATIONS).atShop().onSale.size)
        val cards = waiting(ShortcutDomain.MORE_CARDS).startStair()
        assertEquals(StairsTuning.HAND_SIZE + StairsTuning.SHORTCUT_CARDS, cards.hand.size)
        val paid = waiting(ShortcutDomain.BIG_PAY).copy(stair = 3).startStair()
        val won = paid.copy(score = paid.here.target).playedFirst(1).first
        assertEquals(StairsTuning.SHORTCUT_BIG_PAY, won.pay.found)
        assertTrue(won.waiting.isEmpty())
    }

    @Test
    fun twiceGivesTheNextThingTwice() {
        val twice = newClimb(hero = HeroDomain.MOSS, seed = 1)
            .copy(waiting = listOf(ShortcutDomain.TWICE))
        val seed = (1..200).first { seed ->
            val climb = twice.copy(seed = seed)
            climb.shortcut(climb.here) == ShortcutDomain.BUTTONS
        }
        val after = twice.copy(seed = seed).sneakedPast()
        assertEquals(twice.buttons + 12, after.buttons)
        assertTrue(after.waiting.isEmpty())
    }

    @Test
    fun aComplaintBringsAnotherGuardOnce() {
        val climb = newClimb(hero = HeroDomain.MOSS, seed = 1).copy(
            buttons = 40,
            alterations = setOf(AlterationDomain.COMPLAINTS_BOX),
        )
        val stairs = StairsClimb(record = StairsRecordDomain(), climb = climb)
        stairs.onComplained()
        assertEquals(30, stairs.climb.buttons)
        assertNotEquals(climb.floor().last().rule, stairs.climb.floor().last().rule)
        val once = stairs.climb
        stairs.onComplained()
        assertEquals(once, stairs.climb)
    }

    private val ClimbDomain.pay get() = assertIs<StairsPageDomain.Paid>(page).pay

    @Test
    fun whatIsFoundTwiceIsUsedUpAtOnce() {
        val climb = newClimb(hero = HeroDomain.MOSS, seed = 3)
        val cards = climb.copy(waiting = List(2) { ShortcutDomain.MORE_CARDS }).startStair()
        assertEquals(StairsTuning.HAND_SIZE + 2 * StairsTuning.SHORTCUT_CARDS, cards.hand.size)
        assertTrue(cards.waiting.isEmpty())
        val big = climb.copy(waiting = List(2) { ShortcutDomain.BIG_PAY }, stair = 3).startStair()
        val won = big.copy(score = big.here.target).playedFirst(1).first
        assertEquals(2 * StairsTuning.SHORTCUT_BIG_PAY, won.pay.found)
        assertTrue(won.waiting.isEmpty())
    }

    @Test
    fun aParcelOnTheWayCountsAsOpened() {
        val climb = (1..200).map { newClimb(hero = HeroDomain.MOSS, seed = it) }
            .first { it.shortcut(it.here)?.parcel != null }
            .copy(waiting = listOf(ShortcutDomain.TWICE))
        val stairs = StairsClimb(record = StairsRecordDomain(), climb = climb)
        stairs.onSneaked()
        assertEquals(2, stairs.record.done(GoalDomain.PARCELS_OPENED))
    }

    @Test
    fun whoeverTakesThePlaceOfAGuardIsNobodyElseInTheHouse() {
        for (seed in 1..40) {
            for (house in 0..1) {
                val floors = List(StairsTuning.FLOORS - 1) { house * StairsTuning.FLOORS + it }
                val guards = floors.map { bigGuard(seed = seed, floor = it, passed = 0) }
                assertEquals(guards.size, guards.toSet().size, "seed $seed, house $house")
                for (floor in floors) {
                    val others = (1..5).map { bigGuard(seed = seed, floor = floor, passed = it) }
                    assertEquals(others.size, (others - guards.toSet()).toSet().size)
                }
            }
        }
    }

    private fun bigGuard(seed: Int, floor: Int, passed: Int): RuleDomain? = stairAt(
        seed = seed,
        number = (floor + 1) * StairsTuning.STAIRS_PER_FLOOR,
        terms = StairTerms(rulesPassed = passed),
    ).rule
}
