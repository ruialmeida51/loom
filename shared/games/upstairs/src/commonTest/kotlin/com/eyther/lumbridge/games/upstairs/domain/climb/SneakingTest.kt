package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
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
        val free = waiting(ShortcutDomain.FREE_TABLE).opened()
        assertTrue(checkNotNull(free.shop).charms.all { free.price(it) == 0 })
        assertTrue(free.waiting.isEmpty())
        assertTrue(free.copy(buttons = 9).lookedAgain().treatPrice > 0)
        assertEquals(0, waiting(ShortcutDomain.FREE_LOOK).opened().lookPrice)
        val finished = waiting(ShortcutDomain.FINISHED_CHARM).opened()
        assertNotNull(checkNotNull(finished.shop).charms.first().finish)
        assertEquals(2, waiting(ShortcutDomain.MORE_ALTERATIONS).opened().onSale.size)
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
}
