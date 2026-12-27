package com.eyther.lumbridge.games.upstairs.domain.climb

import androidx.compose.foundation.layout.size
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climbWith
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.under
import com.eyther.lumbridge.games.upstairs.domain.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ParcelsTest {

    @Test
    fun aParcelHoldsWhatItSaysAndLetsGoOfTheRest() {
        for (kind in ParcelKindDomain.entries) {
            for (size in ParcelSizeDomain.entries) {
                val parcel = ParcelDomain(kind = kind, size = size)
                val shop = newClimb(hero = HeroDomain.MOSS, seed = 5).atShop()
                val open = shop.opened(parcel)
                val page = open.parcel
                assertEquals(parcel.inside, page.items.distinct().size, "$parcel")
                assertEquals(size.kept, page.left)
                assertEquals(kind.needsHand, open.hand.isNotEmpty())
                val left = open.left(page)
                assertEquals(shop.page, left.page)
                assertTrue(left.hand.isEmpty())
            }
        }
    }

    @Test
    fun whatIsKeptIsKeptForGood() {
        val shop = newClimb(hero = HeroDomain.MOSS, seed = 5).atShop()
        val cards = shop.keptFirst(ParcelKindDomain.CARDS)
        assertEquals(shop.deck.size + 1, cards.deck.size)
        assertEquals(shop.page, cards.page)
        assertEquals(1, shop.keptFirst(ParcelKindDomain.CHARMS).charms.size)
        val lessons = shop.keptFirst(ParcelKindDomain.LESSONS)
        assertEquals(1, lessons.levels.size)
    }

    @Test
    fun aTreatOutOfAParcelIsUsedAtOnce() {
        val shop = newClimb(hero = HeroDomain.MOSS, seed = 5).atShop()
        val treats = ParcelDomain(kind = ParcelKindDomain.TREATS, size = ParcelSizeDomain.LARGE)
        val open = shop.opened(treats)
        val starch = ParcelItemDomain.Treat(TreatDomain.STARCH)
        val page = open.parcel.copy(items = listOf(starch))
        val first = open.hand.first()
        assertFalse(open.canKeep(item = starch, picked = 0))
        val after = open.kept(item = starch, parcel = page, picked = listOf(first))
        assertEquals(TrimDomain.STARCHED, after.card(first).trim)
        assertTrue(after.treats.isEmpty())
        assertEquals(TreatDomain.STARCH, after.lastTreat)
    }

    @Test
    fun aHugeParcelLetsTwoThingsBeKept() {
        val shop = newClimb(hero = HeroDomain.MOSS, seed = 5).copy(buttons = 99).atShop()
        val huge = ParcelDomain(kind = ParcelKindDomain.LESSONS, size = ParcelSizeDomain.HUGE)
        val climb = shop.withShop { it.copy(parcels = listOf(huge)) }
        val stairs = StairsClimb(record = StairsRecordDomain(), climb = climb)
        stairs.onParcelBought(huge)
        assertEquals(99 - climb.price(huge), stairs.climb.buttons)
        stairs.onItemKept(item = stairs.climb.parcel.items.first(), picked = emptyList())
        assertEquals(1, stairs.climb.parcel.left)
        stairs.onItemKept(item = stairs.climb.parcel.items.first(), picked = emptyList())
        assertEquals(emptyList(), stairs.climb.shop?.parcels)
        assertEquals(1, stairs.record.done(GoalDomain.PARCELS_OPENED))
    }

    private val ClimbDomain.parcel get() = assertIs<StairsPageDomain.Parcel>(page)

    private fun ClimbDomain.keptFirst(kind: ParcelKindDomain): ClimbDomain {
        val open = opened(ParcelDomain(kind = kind, size = ParcelSizeDomain.SMALL))
        val page = open.parcel
        return open.kept(item = page.items.first(), parcel = page, picked = emptyList())
    }

    @Test
    fun aGuardHasNoSayInAParcel() {
        val climb = climbWith("7M KP AW 2B").under(RuleDomain.SMALLER_HAND)
        val open = climb.opened(
            ParcelDomain(kind = ParcelKindDomain.TREATS, size = ParcelSizeDomain.SMALL),
        )
        assertEquals(climb.handSize + StairsTuning.SMALLER_HAND, open.hand.size)
    }

    @Test
    fun nobodyHasTheSameCharmTwice() {
        val offer = CharmOfferDomain(CharmDomain.CANDLE)
        assertFalse(climbWith("7M").with(CharmDomain.CANDLE).canTake(offer))
        assertTrue(climbWith("7M").canTake(offer))
    }
}
