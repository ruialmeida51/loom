package com.eyther.lumbridge.games.upstairs.domain.hands

import com.eyther.lumbridge.games.upstairs.domain.cards
import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import kotlin.test.Test
import kotlin.test.assertEquals

class HandReaderTest {

    @Test
    fun everyKindIsKnown() {
        val hands = mapOf(
            "KM" to HandKindDomain.HIGH_CARD,
            "KM 9P 7W 4B 2M" to HandKindDomain.HIGH_CARD,
            "7M 7P" to HandKindDomain.PAIR,
            "7M 2P 7W" to HandKindDomain.PAIR,
            "7M 7P 2W 2B KM" to HandKindDomain.TWO_PAIR,
            "7M 7P 7W 2B KM" to HandKindDomain.THREE_ALIKE,
            "9M 5P 7W 6B 8M" to HandKindDomain.STRAIGHT,
            "2M 9M 4M KM 7M" to HandKindDomain.FLUSH,
            "7M 2P 7W 2B 7P" to HandKindDomain.FULL_HOUSE,
            "7M 7P 7W 7B 7M" to HandKindDomain.FIVE_ALIKE,
            "7M 7P 7W 7B 2M" to HandKindDomain.FOUR_ALIKE,
            "TM JM QM KM AM" to HandKindDomain.STRAIGHT_FLUSH,
            "7M 7M 7M KM KM" to HandKindDomain.FULL_FLUSH,
            "7M 7M 7M 7M 7M" to HandKindDomain.FIVE_THE_SAME,
        )

        for ((hand, kind) in hands) assertEquals(kind, readHand(cards(hand)).kind, hand)
    }

    @Test
    fun anAceIsHighOrLowButNeverInTheMiddle() {
        assertEquals(HandKindDomain.STRAIGHT, kind("AM 2P 3W 4B 5M"))
        assertEquals(HandKindDomain.STRAIGHT, kind("TM JP QW KB AM"))
        assertEquals(HandKindDomain.HIGH_CARD, kind("QM KP AW 2B 3M"))
    }

    @Test
    fun fourInARowOrOfASuitAreNotEnough() {
        assertEquals(HandKindDomain.HIGH_CARD, kind("5M 6P 7W 8B KM"))
        assertEquals(HandKindDomain.HIGH_CARD, kind("2M 5M 7M 9M KP"))
        assertEquals(HandKindDomain.PAIR, kind("5M 6P 7W 8B 8M"))
    }

    @Test
    fun onlyThePartThatMakesTheHandCounts() {
        assertEquals("K", counted("KM 9P 7W"))
        assertEquals("77", counted("7M 2P 7W KM"))
        assertEquals("7722", counted("7M 7P KM 2W 2B"))
        assertEquals("777", counted("2M 7P 7W 7B KM"))
        assertEquals("59768", counted("5M 9P 7W 6B 8M"))
        // In the order they lie, and not in the order they are worth.
        assertEquals("27727", counted("2P 7M 7W 2B 7P"))
    }

    @Test
    fun fourAreEnoughWithALadder() {
        val ladder = setOf(BendDomain.FOUR_ARE_ENOUGH)

        assertEquals(HandKindDomain.STRAIGHT, kind("5M 6P 7W 8B", ladder))
        assertEquals("5678", counted("5M 6P 7W 8B KM", ladder))
        assertEquals("2579", counted("2M 5M 7M 9M KP", ladder))
        // The run and the suit do not have to be the same four.
        assertEquals(HandKindDomain.STRAIGHT_FLUSH, kind("5M 6M 7M 8P KM", ladder))
        assertEquals("5678K", counted("5M 6M 7M 8P KM", ladder))
        assertEquals(HandKindDomain.THREE_ALIKE, kind("7M 7P 7W KM", ladder))
    }

    @Test
    fun aFrogJumpsOneCardButNotTwo() {
        val frog = setOf(BendDomain.STRAIGHTS_JUMP)

        assertEquals(HandKindDomain.STRAIGHT, kind("2M 4P 6W 8B TM", frog))
        assertEquals(HandKindDomain.STRAIGHT, kind("AM 3P 4W 6B 7M", frog))
        assertEquals(HandKindDomain.HIGH_CARD, kind("2M 5P 6W 8B TM", frog))
        assertEquals(HandKindDomain.STRAIGHT, kind("AM 2P 4W 5B", frog + FourWillDo))
    }

    @Test
    fun suitsRunIntoEachOtherInTheWash() {
        val wash = setOf(BendDomain.SUITS_MIX)

        assertEquals(HandKindDomain.FLUSH, kind("2M 4P 6M 8P KM", wash))
        assertEquals(HandKindDomain.FLUSH, kind("2W 4B 6W 8B KW", wash))
        assertEquals(HandKindDomain.HIGH_CARD, kind("2M 4W 6M 8P KM", wash))
    }

    @Test
    fun aPatchworkCardBelongsToEverySuit() {
        val cards = cards("2M 4M 6M 8M KP")
        val patched = cards.dropLast(1) + cards.last().copy(trim = TrimDomain.PATCHWORK)

        assertEquals(HandKindDomain.HIGH_CARD, readHand(cards).kind)
        assertEquals(HandKindDomain.FLUSH, readHand(patched).kind)
    }

    @Test
    fun everythingCountsAtAParty() {
        assertEquals("772K", counted("7M 7P 2W KM", setOf(BendDomain.ALL_COUNT)))
    }

    @Test
    fun aHandHoldsEverySimplerOne() {
        assertEquals(
            setOf(HandKindDomain.PAIR, HandKindDomain.TWO_PAIR, HandKindDomain.THREE_ALIKE),
            readHand(cards("7M 7P 7W 2B 2M")).holds,
        )
        assertEquals(
            setOf(HandKindDomain.STRAIGHT, HandKindDomain.FLUSH),
            readHand(cards("5M 6M 7M 8M 9M")).holds,
        )
    }

    // The numbers every book about poker gives, over all the hands there are.
    @Test
    fun everyHandOfADeckIsReadRight() {
        val deck = newClimb(hero = HeroDomain.MOSS, seed = 1).deck
        val kinds = mutableMapOf<HandKindDomain, Int>()
        // Every hand with the ace of Moss in it, which is 249,900 of them.
        val first = deck.first { it.rank.name == "ACE" && it.suit == SuitDomain.MOSS }
        val rest = deck - first
        for (a in 0 until 51) for (b in a + 1 until 51) {
            for (c in b + 1 until 51) for (d in c + 1 until 51) {
                val hand = listOf(first, rest[a], rest[b], rest[c], rest[d])
                val kind = readHand(hand).kind
                kinds[kind] = (kinds[kind] ?: 0) + 1
            }
        }

        assertEquals(
            mapOf(
                HandKindDomain.STRAIGHT_FLUSH to 2,
                HandKindDomain.FOUR_ALIKE to 60,
                HandKindDomain.FULL_HOUSE to 360,
                HandKindDomain.FLUSH to 493,
                HandKindDomain.STRAIGHT to 510,
                HandKindDomain.THREE_ALIKE to 5_280,
                HandKindDomain.TWO_PAIR to 11_880,
                HandKindDomain.PAIR to 105_600,
                HandKindDomain.HIGH_CARD to 125_715,
            ),
            kinds,
        )
    }

    private fun kind(hand: String, bends: Set<BendDomain> = emptySet()): HandKindDomain =
        readHand(cards = cards(hand), sight = CardSight(bends)).kind

    private fun counted(hand: String, bends: Set<BendDomain> = emptySet()): String =
        readHand(cards = cards(hand), sight = CardSight(bends)).counted
            .joinToString(separator = "") { "23456789TJQKA"[it.rank.ordinal].toString() }

    private companion object {
        val FourWillDo = BendDomain.FOUR_ARE_ENOUGH
    }
}
