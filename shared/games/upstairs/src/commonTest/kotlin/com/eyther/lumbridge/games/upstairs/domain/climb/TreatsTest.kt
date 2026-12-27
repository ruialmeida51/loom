package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.climbWith
import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain
import com.eyther.lumbridge.games.upstairs.domain.rules
import com.eyther.lumbridge.games.upstairs.domain.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Every treat does what its words say. */
class TreatsTest {

    private val climb = climbWith("7M KP AW 2B").copy(treats = TreatDomain.entries, buttons = 9)
        .with(CharmDomain.CANDLE)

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
            TreatDomain.CACTUS_JUICE to SuitDomain.MOSS,
            TreatDomain.COLD_TEA to SuitDomain.PIP,
            TreatDomain.LAMP_OIL to SuitDomain.WICK,
            TreatDomain.FLOOR_WAX to SuitDomain.BRAM,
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
        assertEquals(2, use(TreatDomain.MYSTERY_PARCEL).charms.size)
        assertEquals(climb.hands + 1, use(TreatDomain.SECOND_WIND).hands)
    }

    @Test
    fun treatsThatFinishOrSealACard() {
        val seals = mapOf(
            TreatDomain.GOLD_WAX to WaxDomain.GOLD,
            TreatDomain.RED_WAX to WaxDomain.RED,
            TreatDomain.BLUE_WAX to WaxDomain.BLUE,
            TreatDomain.PURPLE_WAX to WaxDomain.PURPLE,
        )
        for ((treat, wax) in seals) assertEquals(wax, changed(treat, 0).first().wax)
        val finishes = (1..200).map { luck ->
            climb.copy(luck = luck)
                .used(treat = TreatDomain.GOOD_VARNISH, picked = listOf(0))
                .card(0)
                .finish
        }
        assertEquals((FinishDomain.entries - FinishDomain.SEE_THROUGH).toSet(), finishes.toSet())
    }

    @Test
    fun ghostNotesGiveMuchAndTakeSomething() {
        val rich = climb.with(CharmDomain.CANDLE, CharmDomain.JAM)
        fun use(treat: TreatDomain, climb: ClimbDomain = rich) =
            climb.used(treat = treat, picked = emptyList())
        val possessed = use(TreatDomain.POSSESSION).charms.single()
        assertEquals(FinishDomain.RAINBOW, possessed.finish)
        val photo = use(TreatDomain.FADING_PHOTO)
        assertEquals(rich.places + 1, photo.places)
        assertEquals(rich.handSize - 1, photo.handSize)
        val held = rich.copy(hand = rich.deck.take(8).map { it.id })
        val burnt = use(TreatDomain.BONFIRE, climb = held)
        assertEquals(held.deck.size - 5, burnt.deck.size)
        assertEquals(29, burnt.buttons)
        val dressed = use(TreatDomain.MASQUERADE)
        assertEquals(rich.deck.size + 2, dressed.deck.size)
        assertTrue(dressed.deck.takeLast(3).all { it.rank.isFace && it.trim != null })
        val family = use(TreatDomain.FAMILY_REUNION)
        assertEquals(1, family.hand.map { family.card(it).suit }.distinct().size)
        val coats = use(TreatDomain.MATCHING_COATS)
        assertEquals(1, coats.hand.map { coats.card(it).rank }.distinct().size)
        assertEquals(rich.handSize - 1, coats.handSize)
        val will = use(TreatDomain.LAST_WILL)
        assertEquals(RarityDomain.RARE, will.charms.last().charm.rules.rarity)
        assertEquals(0, will.buttons)
        val key = use(TreatDomain.PENTHOUSE_KEY)
        assertEquals(RarityDomain.ODD, key.charms.last().charm.rules.rarity)
        val night = use(TreatDomain.LONG_NIGHT)
        assertTrue(HandKindDomain.entries.all { night.level(it) == 2 })
        assertEquals(climb.deck.size + 2, changedDeck(TreatDomain.SEANCE))
    }

    @Test
    fun anEchoIsTheTreatBefore() {
        val climb = this.climb.copy(treats = listOf(TreatDomain.PIGGY_BANK, TreatDomain.ECHO))
        assertFalse(climb.canUse(treat = TreatDomain.ECHO, picked = 0))
        val after = climb.used(treat = TreatDomain.PIGGY_BANK, picked = emptyList())
            .used(treat = TreatDomain.ECHO, picked = emptyList())
        assertEquals(listOf(TreatDomain.PIGGY_BANK), after.treats)
    }

    @Test
    fun aTreatAsksForTheRightNumberOfCards() {
        assertFalse(climb.canUse(treat = TreatDomain.STARCH, picked = 0))
        assertTrue(climb.canUse(treat = TreatDomain.STARCH, picked = 2))
        assertFalse(climb.canUse(treat = TreatDomain.STARCH, picked = 3))
        assertFalse(climb.canUse(treat = TreatDomain.HAND_MIRROR, picked = 1))
        val table = climb.copy(hand = emptyList()).atShop()
        assertFalse(table.canUse(treat = TreatDomain.STARCH, picked = 1))
        assertTrue(table.canUse(treat = TreatDomain.PIGGY_BANK, picked = 0))
    }

    @Test
    fun aTreatIsGoneOnceItIsUsed() {
        for (treat in TreatDomain.entries - GivesMore) {
            val used = climb.used(treat = treat, picked = listOf(0, 1).take(treat.cardsForTest))

            assertEquals(TreatDomain.entries - treat, used.treats)
        }
    }

    private val TreatDomain.cardsForTest: Int
        get() = if (this == TreatDomain.HAND_MIRROR) 2 else 1

    private fun changedDeck(treat: TreatDomain): Int =
        climb.used(treat = treat, picked = listOf(0)).deck.size

    private fun changed(treat: TreatDomain, vararg picked: Int): List<CardDomain> {
        val after = climb.used(treat = treat, picked = picked.toList())
        return picked.map(after::card)
    }

    private companion object {
        val GivesMore = setOf(TreatDomain.ECHO, TreatDomain.HAMPER)
    }

    @Test
    fun theKeyNeedsSomethingToFind() {
        val odd = CharmDomain.entries.filter { it.rules.rarity == RarityDomain.ODD }
        val empty = climb.copy(charms = emptyList())
        assertTrue(empty.canUse(treat = TreatDomain.PENTHOUSE_KEY, picked = 0))
        val locked = empty.copy(locked = odd.toSet())
        assertFalse(locked.canUse(treat = TreatDomain.PENTHOUSE_KEY, picked = 0))
    }

    @Test
    fun anEchoOutOfAParcelNeedsAPocketAndNeverRepeatsGhosts() {
        val used = climb.copy(treats = emptyList())
            .did(treat = TreatDomain.YEAST, picked = listOf(1))
            .did(treat = TreatDomain.GOLD_WAX, picked = listOf(1))
        assertEquals(TreatDomain.YEAST, used.lastTreat)
        val echo = ParcelItemDomain.Treat(TreatDomain.ECHO)
        assertTrue(used.canKeep(item = echo, picked = 0))
        val full = used.copy(treats = List(used.treatPlaces) { TreatDomain.YEAST })
        assertFalse(full.canKeep(item = echo, picked = 0))
        val hampers = TreatDomain.entries.filter { it.effect is TreatEffectDomain.GivesTreats }
        assertTrue(hampers.isNotEmpty())
        for (hamper in hampers) {
            assertTrue(used.canKeep(item = ParcelItemDomain.Treat(hamper), picked = 0))
            assertFalse(full.canKeep(item = ParcelItemDomain.Treat(hamper), picked = 0))
            assertTrue(full.canUse(treat = hamper, picked = 0))
        }
    }
}
