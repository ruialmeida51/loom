package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.playedFirst
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Every alteration does what its words say. */
class AlterationsTest {
    private val climb = newClimb(hero = HeroDomain.PIP, seed = 4)

    @Test
    fun theSecondOneOfAPairNeedsTheFirst() {
        for (seed in 1..100) {
            val offered = newClimb(hero = HeroDomain.MOSS, seed = seed).onSale
            assertEquals(1, offered.size)
            assertTrue(offered.all { it.after == null })
        }
        val later = climb.copy(
            alterations = AlterationDomain.entries.filter { it.after == null }.toSet(),
            onSale = emptyList(),
        ).withAlterationsOnSale()
        assertNotNull(later.onSale.single().after)
    }

    @Test
    fun roomIsMade() {
        assertEquals(climb.handSize + 1, climb.with(AlterationDomain.CARD_TABLE).handSize)
        assertEquals(climb.places + 1, climb.with(AlterationDomain.FALSE_WALL).places)
        assertEquals(climb.treatPlaces + 1, climb.with(AlterationDomain.DEEP_POCKETS).treatPlaces)
        val start = climb.startStair()
        assertEquals(start.hands + 1, climb.with(AlterationDomain.HANDRAIL).startStair().hands)
        assertEquals(start.swaps + 1, climb.with(AlterationDomain.LAUNDRY_CHUTE).startStair().swaps)
        val basement = climb.copy(stair = 4).with(AlterationDomain.BASEMENT)
        assertEquals(climb.here.target, basement.here.target)
        assertEquals(start.hands - 1, basement.startStair().hands)
    }

    @Test
    fun theShopGetsBetter() {
        val shop = climb.copy(buttons = 90).atShop()
        val table = checkNotNull(climb.with(AlterationDomain.LONGER_TABLE).atShop().shop)
        assertEquals(StairsTuning.CHARMS_FOR_SALE + 1, table.charms.size)
        assertEquals(shop.lookPrice - 2, shop.with(AlterationDomain.REVOLVING_DOOR).lookPrice)
        assertTrue(shop.with(AlterationDomain.SALE_SIGN).treatPrice < shop.treatPrice)
        assertEquals(1, shop.with(AlterationDomain.CLEARANCE_SIGN).treatPrice)
    }

    @Test
    fun savingsBringInMore() {
        fun interest(vararg built: AlterationDomain): Int {
            val start = climb.with(*built).startStair().copy(buttons = 90)
            val won = start.copy(score = start.here.target).playedFirst(1).first
            return assertIs<StairsPageDomain.Paid>(won.page).pay.interest
        }
        assertEquals(5, interest())
        assertEquals(10, interest(AlterationDomain.SAVINGS_JAR))
        assertEquals(18, interest(AlterationDomain.SAVINGS_JAR, AlterationDomain.WALL_SAFE))
    }

    @Test
    fun oneIsBoughtOnceAndNeverComesAgain() {
        val stairs = StairsClimb(
            record = StairsRecordDomain(),
            climb = climb.copy(buttons = 30).atShop(),
        )
        val offered = stairs.climb.onSale.single()
        stairs.onAlterationBought(offered)
        stairs.onAlterationBought(offered)
        assertEquals(20, stairs.climb.buttons)
        assertEquals(setOf(offered), stairs.climb.alterations)
        assertTrue(stairs.climb.onSale.isEmpty())
    }

    private fun ClimbDomain.with(vararg built: AlterationDomain): ClimbDomain =
        copy(alterations = alterations + built)

    @Test
    fun anotherGuardOnTheWayIsNoComplaint() {
        val met = climb.copy(buttons = 90, rulesPassed = 1, page = StairsPageDomain.Choosing)
            .with(AlterationDomain.COMPLAINTS_BOX)
        assertTrue(met.canComplain)
        assertFalse(met.complained().canComplain)
    }
}
