package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.climbWith
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Every treat does what its words say. */
class TreatsTest {

    private val climb = climbWith("7M KP AW 2B").copy(treats = TreatDomain.entries, buttons = 9)

    @Test
    fun treatsThatChangeTheDeck() {
        val copied = climb.used(treat = TreatDomain.CARBON_PAPER, picked = listOf(1))
        assertEquals(climb.deck.size + 1, copied.deck.size)
        assertEquals(climb.card(1).copy(id = copied.hand.last()), copied.card(copied.hand.last()))

        val binned = climb.used(treat = TreatDomain.PEDAL_BIN, picked = listOf(0, 1))
        assertEquals(climb.deck.drop(2), binned.deck)
        assertEquals(listOf(2, 3), binned.hand)

        val risen = climb.used(treat = TreatDomain.YEAST, picked = listOf(1, 2))
        assertEquals(RankDomain.ACE, risen.card(1).rank)
        assertEquals(RankDomain.TWO, risen.card(2).rank)

        val twins = climb.used(treat = TreatDomain.HAND_MIRROR, picked = listOf(1, 3))
        assertEquals(climb.card(1).copy(id = 3), twins.card(3))
        assertEquals(climb.card(1), twins.card(1))
    }

    @Test
    fun treatsThatChangeASuit() {
        val suits = mapOf(
            TreatDomain.CACTUS_JUICE to HeroDomain.MOSS,
            TreatDomain.COLD_TEA to HeroDomain.PIP,
            TreatDomain.LAMP_OIL to HeroDomain.WICK,
            TreatDomain.FLOOR_WAX to HeroDomain.BRAM,
        )
        for ((treat, suit) in suits) {
            assertEquals(List(3) { suit }, changed(treat, 0, 1, 2).map { it.suit })
        }
    }

    @Test
    fun treatsThatTrimACard() {
        val trims = mapOf(
            TreatDomain.STARCH to TrimDomain.STARCHED,
            TreatDomain.HOT_SAUCE to TrimDomain.SPICED,
            TreatDomain.NEEDLE_AND_THREAD to TrimDomain.PATCHWORK,
            TreatDomain.PORCELAIN_GLAZE to TrimDomain.PORCELAIN,
            TreatDomain.OUIJA_BOARD to TrimDomain.HAUNTED,
            TreatDomain.GOLD_LEAF to TrimDomain.GILDED,
            TreatDomain.WOOLLY_JUMPER to TrimDomain.COSY,
        )
        for ((treat, trim) in trims) assertEquals(trim, changed(treat, 0).first().trim)
    }

    @Test
    fun treatsThatNeedNoCards() {
        fun use(treat: TreatDomain, climb: ClimbDomain = this.climb) =
            climb.used(treat = treat, picked = emptyList())

        assertEquals(18, use(TreatDomain.PIGGY_BANK).buttons)
        assertEquals(70, use(TreatDomain.PIGGY_BANK, climb.copy(buttons = 50)).buttons)
        assertEquals(1, use(TreatDomain.MYSTERY_PARCEL).charms.size)
        assertEquals(climb.hands + 1, use(TreatDomain.SECOND_WIND).hands)
    }

    @Test
    fun aTreatAsksForTheRightNumberOfCards() {
        assertFalse(climb.canUse(treat = TreatDomain.STARCH, picked = 0))
        assertTrue(climb.canUse(treat = TreatDomain.STARCH, picked = 2))
        assertFalse(climb.canUse(treat = TreatDomain.STARCH, picked = 3))
        assertFalse(climb.canUse(treat = TreatDomain.HAND_MIRROR, picked = 1))
        assertFalse(climb.opened().canUse(treat = TreatDomain.STARCH, picked = 1))
        assertTrue(climb.opened().canUse(treat = TreatDomain.PIGGY_BANK, picked = 0))
    }

    @Test
    fun aTreatIsGoneOnceItIsUsed() {
        for (treat in TreatDomain.entries) {
            val used = climb.used(treat = treat, picked = listOf(0, 1).take(treat.cardsForTest))

            assertEquals(TreatDomain.entries - treat, used.treats)
        }
    }

    private val TreatDomain.cardsForTest: Int
        get() = if (this == TreatDomain.HAND_MIRROR) 2 else 1

    private fun changed(treat: TreatDomain, vararg picked: Int): List<CardDomain> {
        val after = climb.used(treat = treat, picked = picked.toList())
        return picked.map(after::card)
    }
}
