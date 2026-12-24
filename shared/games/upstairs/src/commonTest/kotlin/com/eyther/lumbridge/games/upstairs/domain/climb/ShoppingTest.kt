package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ShoppingTest {

    @Test
    fun theTableIsFullAndNeverHasWhatIsHereOrNotFoundYet() {
        val locked = StairsRecordDomain().locked
        for (seed in 1..200) {
            val climb = newClimb(hero = HeroDomain.MOSS, seed = seed, locked = locked)
                .with(CharmDomain.CANDLE, CharmDomain.JAM)
            val shop = checkNotNull(climb.opened().shop)

            assertEquals(StairsTuning.CHARMS_FOR_SALE, shop.charms.distinct().size)
            assertTrue(shop.charms.none { it in locked || climb.has(it) })
            assertEquals(StairsTuning.TREATS_FOR_SALE, shop.treats.distinct().size)
            assertEquals(StairsTuning.LESSONS_FOR_SALE, shop.lessons.distinct().size)
            assertTrue(shop.lessons.none { it.secret })
        }
    }

    // Those at home who climb the same stairs find the same things, whatever each has bought.
    @Test
    fun whatSomebodyOwnsOnlyChangesItsOwnPlaceOnTheTable() {
        for (seed in 1..200) {
            val climb = newClimb(hero = HeroDomain.MOSS, seed = seed)
            val table = checkNotNull(climb.opened().shop).charms
            val other = CharmDomain.entries.first { it !in table }

            val owner = climb.with(other)
            assertEquals(table, checkNotNull(owner.opened().shop).charms)
        }
    }

    @Test
    fun aNewLookCostsMoreEachTime() {
        val stairs = shopping(buttons = 20)
        val first = stairs.climb.shop

        stairs.onLookedAgain()
        assertEquals(16, stairs.climb.buttons)
        assertNotEquals(first, stairs.climb.shop)
        stairs.onLookedAgain()
        assertEquals(11, stairs.climb.buttons)
        stairs.onLookedAgain()
        stairs.onLookedAgain()
        assertEquals(5, stairs.climb.buttons)
    }

    @Test
    fun whatIsBoughtIsGoneFromTheTable() {
        val stairs = shopping(buttons = 60)
        val shop = checkNotNull(stairs.climb.shop)
        val charm = shop.charms.first()
        val kind = shop.lessons.first()

        stairs.onCharmBought(charm)
        stairs.onTreatBought(shop.treats.first())
        stairs.onPractised(kind)

        val after = stairs.climb
        val cost = charm.price + StairsTuning.TREAT_PRICE + StairsTuning.LESSON_PRICE
        assertEquals(60 - cost, after.buttons)
        assertEquals(shop.charms.drop(1), after.shop?.charms)
        assertTrue(after.has(charm))
        assertEquals(2, after.level(kind))
        assertEquals(shop.treats.take(1), after.treats)
    }

    @Test
    fun nothingIsBoughtWithoutButtonsOrRoom() {
        val poor = shopping(buttons = 1)
        val before = poor.climb
        poor.onCharmBought(checkNotNull(before.shop).charms.first())
        poor.onTreatBought(checkNotNull(before.shop).treats.first())
        poor.onPractised(checkNotNull(before.shop).lessons.first())
        poor.onLookedAgain()
        assertEquals(before, poor.climb)

        val full = shopping(buttons = 99).climb.with(
            CharmDomain.CANDLE,
            CharmDomain.JAM,
            CharmDomain.TOOTH,
            CharmDomain.DUCK,
            CharmDomain.KEY,
        )
        assertFalse(full.canBuy(CharmDomain.THIMBLE))
    }

    @Test
    fun whatMultipliesGoesLastByItself() {
        val climb = newClimb(hero = HeroDomain.MOSS, seed = 1).copy(buttons = 99).opened()
            .bought(CharmDomain.TWO_SHEETS)
            .bought(CharmDomain.WOODEN_SPOON)

        assertEquals(
            listOf(CharmDomain.WOODEN_SPOON, CharmDomain.TWO_SHEETS),
            climb.charms.map { it.charm },
        )
        assertEquals(
            listOf(CharmDomain.TWO_SHEETS, CharmDomain.WOODEN_SPOON),
            climb.moved(charm = CharmDomain.TWO_SHEETS, places = -1).charms.map { it.charm },
        )
    }

    @Test
    fun aSoldCharmBringsHalfItsPrice() {
        val stairs = shopping(buttons = 0, CharmDomain.CANDLE)

        stairs.onCharmSold(CharmDomain.CANDLE)

        assertEquals(CharmDomain.CANDLE.price / 2, stairs.climb.buttons)
        assertTrue(stairs.climb.charms.isEmpty())
    }

    @Test
    fun everyWayAroundAStairLeadsSomewhere() {
        val found = mutableSetOf<ShortcutDomain>()
        for (seed in 1..60) {
            val before = newClimb(hero = HeroDomain.MOSS, seed = seed).opened()
            val shortcut = checkNotNull(before.shortcut(before.ahead))
            val after = before.sneakedPast()
            found += shortcut

            assertEquals(before.stair + 1, after.stair)
            assertEquals(1, after.sneaks)
            when (shortcut) {
                ShortcutDomain.BUTTONS -> assertEquals(before.buttons + 6, after.buttons)
                ShortcutDomain.CHARM -> assertEquals(1, after.charms.size)
                ShortcutDomain.PRACTICE -> assertEquals(3, after.level(HandKindDomain.PAIR))
                ShortcutDomain.TREATS -> assertEquals(2, after.treats.size)
            }
        }
        assertEquals(ShortcutDomain.entries.toSet(), found)
    }

    @Test
    fun nobodySneaksPastABigStair() {
        val stairs = StairsClimb(
            record = StairsRecordDomain(),
            climb = newClimb(hero = HeroDomain.MOSS, seed = 1).copy(stair = 2).opened(),
        )
        val before = stairs.climb

        stairs.onSneaked()

        assertEquals(before, stairs.climb)
    }

    private fun shopping(buttons: Int, vararg charms: CharmDomain): StairsClimb {
        val climb: ClimbDomain = newClimb(hero = HeroDomain.MOSS, seed = 1)
            .with(*charms)
            .copy(buttons = buttons)
        return StairsClimb(record = StairsRecordDomain(), climb = climb.opened())
    }
}
