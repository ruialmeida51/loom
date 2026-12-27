package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.climb.atShop
import com.eyther.lumbridge.games.upstairs.domain.climb.bought
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.handSize
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.climb.lessonPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.lookPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.lookedAgain
import com.eyther.lumbridge.games.upstairs.domain.climb.practised
import com.eyther.lumbridge.games.upstairs.domain.climb.price
import com.eyther.lumbridge.games.upstairs.domain.climb.rule
import com.eyther.lumbridge.games.upstairs.domain.climb.sold
import com.eyther.lumbridge.games.upstairs.domain.climb.startStair
import com.eyther.lumbridge.games.upstairs.domain.climb.swapped
import com.eyther.lumbridge.games.upstairs.domain.climb.treatPlaces
import com.eyther.lumbridge.games.upstairs.domain.climb.used
import com.eyther.lumbridge.games.upstairs.domain.climb.withCards
import com.eyther.lumbridge.games.upstairs.domain.climb.without
import com.eyther.lumbridge.games.upstairs.domain.climb.worth
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PayDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Every charm does what its words say. The numbers are worked out by hand. */
class CharmsTest {

    // The kind of hand is worth: a pair 10 × 2, three alike 30 × 3, four alike 60 × 7, a full
    // house 40 × 5, a straight and a flush 35 × 4. The cards that count come on top.
    @Test
    fun everyCharmThatChangesAScoreDoesSoByWhatItSays() {
        for (case in Cases) {
            val climb = climbWith(plays = case.plays, holds = case.holds)
                .copy(charms = listOf(OwnedCharmDomain(charm = case.charm, grown = case.grown)))
            val given = case.given(climb)

            assertEquals(
                expected = case.score.toString(),
                actual = given.scoreOf(case.plays.split(' ').size),
                message = case.charm.name,
            )
        }
    }

    @Test
    fun everyCharmIsTested() {
        val tested = Cases.map { it.charm } + TestedBelow

        assertEquals(CharmDomain.entries.toSet(), tested.toSet())
    }

    @Test
    fun charmsThatAskForSomethingDoNothingWithoutIt() {
        val without = mapOf(
            CharmDomain.CANDLE to "KM 7P",
            CharmDomain.MITTENS to "KM 7P",
            CharmDomain.TWO_SHEETS to "KM 7P",
            CharmDomain.SERVANTS_BELL to "7M 7P",
            CharmDomain.KNOCKER to "7M 7P",
            CharmDomain.STAIR_RUG to "7M 7P",
            CharmDomain.BANISTER to "7M 7P",
            CharmDomain.JAM to "7M 7P",
            CharmDomain.HEART to "7M 7P",
            CharmDomain.CANDELABRA to "7M 7P",
            CharmDomain.FAMILY_PORTRAIT to "7M 7P",
            CharmDomain.THIMBLE to "7M 7P 7W 7B",
            CharmDomain.NIGHTCAP to "7M 7P",
            CharmDomain.PEPPER to "7M 7P",
            CharmDomain.LAST_GUEST to "7M 7P",
            CharmDomain.MUSIC_BOX to "7M 7P",
            CharmDomain.CUCKOO_CLOCK to "7M 7P",
            CharmDomain.CACTUS_FLOWER to "7W 7P",
            CharmDomain.TEA_COSY to "7W 7M",
            CharmDomain.SPARE_BULB to "7M 7P",
            CharmDomain.DUSTPAN to "7M 7P",
            CharmDomain.ODD_SOCK to "8M 8P",
            CharmDomain.SLIPPERS to "7M 7P",
            CharmDomain.TOOTH to "7M 7P",
            CharmDomain.BOW_TIE to "AM AP",
            CharmDomain.KEY to "AM AP",
            CharmDomain.DUST_BUNNY to "6M 6P",
            CharmDomain.OPERA_GLASSES to "TM TP",
            CharmDomain.SLEEPING_DUKE to "JM JP",
            CharmDomain.UMBRELLA to "7M 7P",
            CharmDomain.BRAID to "7M 7P",
            CharmDomain.NUTCRACKER to "7M 7P",
            CharmDomain.KITE to "7M 7P",
            CharmDomain.PAINTBOX to "7M 7P",
            CharmDomain.LIPSTICK to "7M 7P",
            CharmDomain.TELEPHONE to "7M 7P",
            CharmDomain.SNAIL to "7M 7P",
            CharmDomain.THORN to "7W 7P",
            CharmDomain.TEASPOON to "7W 7M",
            CharmDomain.DOORSTOP to "7W 7M",
            CharmDomain.SCOREBOARD to "7W 7M",
            CharmDomain.PERISCOPE to "7W 7M",
        )
        for ((charm, plays) in without) {
            val climb = climbWith(plays)
            val count = plays.split(' ').size

            assertEquals(climb.scoreOf(count), climb.with(charm).scoreOf(count), charm.name)
        }
    }

    @Test
    fun aHandCanHoldASmallerOne() {
        val house = climbWith("7M 7P 7W QB QM")

        // (40 + 41) × (5 + 8 + 14)
        assertEquals(
            "2187",
            house.with(CharmDomain.MITTENS, CharmDomain.SERVANTS_BELL).scoreOf(5),
        )
    }

    @Test
    fun theDieDecides() {
        val scores = (1..200).map { luck ->
            climbWith("7M 7P").with(CharmDomain.DIE).copy(luck = luck).scoreOf(2).toInt()
        }

        assertTrue(scores.all { it % 24 == 0 })
        assertEquals(48, scores.min())
        assertEquals(24 * 25, scores.max())
    }

    @Test
    fun theMagnetPaysHalfTheTimeAndWithACloverAlways() {
        fun paid(vararg charms: CharmDomain) = (1..200).map { luck ->
            climbWith("KM KP").with(*charms).copy(luck = luck).playedFirst(2).second.buttons
        }

        assertEquals(setOf(0, 2, 4), paid(CharmDomain.MAGNET).toSet())
        assertEquals(setOf(4), paid(CharmDomain.CLOVER, CharmDomain.MAGNET).toSet())
    }

    @Test
    fun theLookingGlassDoesWhatTheNextOneDoes() {
        val climb = climbWith("7M 7P")
        val glass = CharmDomain.LOOKING_GLASS
        val spoon = CharmDomain.WOODEN_SPOON

        // 24 × (2 + 4 + 4), and the glass has nothing to look at when it comes last.
        assertEquals("240", climb.with(glass, spoon).scoreOf(2))
        assertEquals("144", climb.with(spoon, glass).scoreOf(2))
        assertEquals(10, climb.with(glass, CharmDomain.OCTOPUS).handSize)
    }

    @Test
    fun thePeriscopeDoesWhatTheFirstOneDoes() {
        val climb = climbWith("7M 7P")
        val periscope = CharmDomain.PERISCOPE
        val spoon = CharmDomain.WOODEN_SPOON
        assertEquals("240", climb.with(spoon, periscope).scoreOf(2))
        assertEquals("144", climb.with(periscope, spoon).scoreOf(2))
        // Two mirrors that only see each other.
        assertEquals("48", climb.with(periscope, CharmDomain.LOOKING_GLASS).scoreOf(2))
    }

    @Test
    fun theScoreboardCountsTheUncommonOnes() {
        val climb = climbWith("7M 7P").with(CharmDomain.KEY, CharmDomain.SCOREBOARD)
        assertEquals("72", climb.scoreOf(2))
    }

    @Test
    fun charmsThatPayForCards() {
        val prism = climbWith("7W 7P").with(CharmDomain.PRISM)
        assertEquals(1, prism.playedFirst(2).second.buttons)
        val receipt = climbWith("7W 7P").changed(0) { it.copy(trim = TrimDomain.GILDED) }
        assertEquals(5, receipt.with(CharmDomain.RECEIPT).playedFirst(2).second.buttons)
    }

    @Test
    fun theTiaraGildsEveryFaceThatCounts() {
        val after = climbWith("KM KP QW").with(CharmDomain.TIARA).playedFirst(3).first
        assertEquals(
            listOf(TrimDomain.GILDED, TrimDomain.GILDED, null),
            after.deck.take(3).map { it.trim },
        )
    }

    @Test
    fun theDoorstopAndTheTelescopeWorkSomeOfTheTime() {
        fun scores(plays: String, charm: CharmDomain) = (1..200).map { luck ->
            climbWith(plays).with(charm).copy(luck = luck).playedFirst(2)
        }
        val doorstop = scores(plays = "7B 7P", charm = CharmDomain.DOORSTOP)
        assertEquals(setOf("48", "72"), doorstop.map { it.second.score.toString() }.toSet())
        val telescope = scores(plays = "7M 7P", charm = CharmDomain.TELESCOPE)
        assertTrue(telescope.count { it.first.level(HandKindDomain.PAIR) == 2 } in 30..70)
        // (24 + 15) × (2 + 1)
        assertEquals(setOf("48", "117"), telescope.map { it.second.score.toString() }.toSet())
    }

    @Test
    fun theTeaTrolleyBringsATreatToEveryStair() {
        val climb = climbWith("7M 7P").with(CharmDomain.TEA_TROLLEY).startStair()
        assertEquals(1, climb.treats.size)
        assertEquals(climb.treatPlaces, climb.startStair().startStair().treats.size)
    }

    @Test
    fun theSchoolbagMakesLessonsFree() {
        val climb = climbWith("7M 7P").atShop()
        val lessons = ParcelDomain(kind = ParcelKindDomain.LESSONS, size = ParcelSizeDomain.HUGE)
        assertEquals(0, climb.with(CharmDomain.SCHOOLBAG).lessonPrice)
        assertEquals(0, climb.with(CharmDomain.SCHOOLBAG).price(lessons))
        assertTrue(climb.price(lessons) > 0)
    }

    @Test
    fun theBananaDoesNotLastForEver() {
        val gone = (1..300).count { luck ->
            beaten(climbWith("7M 7P").with(CharmDomain.BANANA).copy(luck = luck)).charms.isEmpty()
        }
        assertTrue(gone in 25..80, "$gone of 300")
    }

    @Test
    fun glassesMakeEveryCardAFace() {
        val climb = climbWith("7M 7P").with(CharmDomain.SUNGLASSES, CharmDomain.BOW_TIE)

        // (24 + 2 × 30) × 2
        assertEquals("168", climb.scoreOf(2))
    }

    @Test
    fun theWateringCanTeachesTheCardsThatCount() {
        val (after, counted) = climbWith("7M 7P 2W").with(CharmDomain.WATERING_CAN).playedFirst(3)

        // What they learn counts at once.
        assertEquals("${34 * 2}", counted.score.toString())
        assertEquals(listOf(5, 5, 0), after.deck.take(3).map { it.learned })
    }

    @Test
    fun charmsThatMakeRoom() {
        val climb = climbWith("7M 7P")
        val plain = climb.startStair()

        assertEquals(climb.handSize + 1, climb.with(CharmDomain.OCTOPUS).handSize)
        assertEquals(plain.swaps + 1, climb.with(CharmDomain.DUCK).startStair().swaps)
        assertEquals(plain.hands + 1, climb.with(CharmDomain.BAT).startStair().hands)
    }

    @Test
    fun charmsThatHelpInTheShop() {
        val climb = climbWith("7M 7P").atShop()

        assertEquals(0, climb.with(CharmDomain.CHICK).atShop().lookPrice)
        assertTrue(climb.copy(buttons = 0).with(CharmDomain.MUG).canPay(15))
        assertTrue(!climb.copy(buttons = 0).with(CharmDomain.MUG).canPay(16))
        assertTrue(!climb.copy(buttons = 0).canPay(1))
    }

    @Test
    fun charmsThatPayAfterAStair() {
        assertEquals(4, pay(climbWith("7M 7P").with(CharmDomain.TOKEN)).charms)
        assertEquals(6, pay(climbWith("7M 7P").with(CharmDomain.PAPER_CLIP)).charms)

        val rocket = climbWith("7M 7P").with(CharmDomain.ROCKET)
        assertEquals(1, pay(rocket).charms)
        val big = rocket.under(RuleDomain.FIRST_HAND_HALVED)
        assertEquals(1, pay(big).charms)
        assertEquals(3, beaten(big).charms.first().grown)
    }

    @Test
    fun aMothballIsWorthMoreAfterEveryStair() {
        val climb = climbWith("7M 7P").with(CharmDomain.MOTHBALL)
        val before = climb.charms.first().worth

        assertEquals(before + 3, beaten(climb).charms.first().worth)
    }

    @Test
    fun theShieldKeepsRulesAway() {
        val climb = climbWith("7M 7P").under(RuleDomain.NO_SWAPS)

        assertEquals(RuleDomain.NO_SWAPS, climb.rule)
        assertNull(climb.with(CharmDomain.SHIELD).rule)
    }

    @Test
    fun theShieldAlsoKeepsAwayWhatARuleAsksFor() {
        val climb = climbWith("7M 7P").under(RuleDomain.MORE_POINTS)
        val without = climb.with(CharmDomain.SHIELD).here

        assertEquals(climb.here.target * 2, without.target * 3)
        assertTrue(without.isBig)
    }

    @Test
    fun theTeddyFallsOnceWhenItWasClose() {
        fun last(part: Int, vararg charms: CharmDomain = arrayOf(CharmDomain.TEDDY)) =
            climbWith("7M 7P").with(*charms).let { climb ->
                climb.copy(hands = 1, score = climb.here.target * part / 100).playedFirst(1).first
            }

        val saved = last(30)
        assertIs<StairsPageDomain.Paid>(saved.page)
        assertTrue(saved.charms.isEmpty())
        assertIs<StairsPageDomain.Over>(last(10).page)
        val copied = last(30, CharmDomain.LOOKING_GLASS, CharmDomain.TEDDY)
        assertIs<StairsPageDomain.Paid>(copied.page, "A copy does not get in its way")
    }

    @Test
    fun whatGrowsAndShrinksDoesSoWhenItSays() {
        fun after(charm: CharmDomain, act: ClimbDomain.() -> ClimbDomain) =
            climbWith(plays = "7M 7P", holds = "KM KP").with(charm).act().charms

        val played: ClimbDomain.() -> ClimbDomain = { playedFirst(2).first }
        assertEquals(19, after(CharmDomain.TOAST, played).first().grown)
        assertEquals(1, after(CharmDomain.HONEY, played).first().grown)
        assertEquals(0, after(CharmDomain.HONEY) { played().swapped(hand.take(1)) }.first().grown)
        assertEquals(
            2,
            after(CharmDomain.HONEY) {
                playedFirst(1).first.playedFirst(1).first.playedFirst(1).first
                    .let { it.swapped(it.hand.take(3)) }
            }.first().grown,
        )
        assertEquals(4, after(CharmDomain.BISCUIT, ::beaten).first().grown)
        assertEquals(1, after(CharmDomain.WHALE, played).first().grown)
        assertEquals(0, after(CharmDomain.WHALE) { played().played(hand) }.first().grown)
        assertEquals(
            1,
            after(CharmDomain.POLISH) { practised(HandKindDomain.PAIR) }.first().grown,
        )
        assertEquals(2, after(CharmDomain.DUSTER) { without(setOf(0, 1)) }.first().grown)
        assertEquals(
            1,
            after(CharmDomain.JUMBLE_SALE) {
                atShop().bought(CharmOfferDomain(CharmDomain.CANDLE)).sold(CharmDomain.CANDLE)
            }.first().grown,
        )
        assertEquals(9, after(CharmDomain.SODA, played).first().grown)
        assertEquals(95, after(CharmDomain.NOODLES) { swapped(hand.take(1)) }.first().grown)
        assertEquals(85, after(CharmDomain.NOODLES) { swapped(hand.take(3)) }.first().grown)
        assertEquals(0, after(CharmDomain.TROUSERS, played).first().grown)
        assertEquals(1, after(CharmDomain.TROUSERS) { playedFirst(4).first }.first().grown)
        assertEquals(1, after(CharmDomain.DISCO_BALL) { atShop().lookedAgain() }.first().grown)
        assertEquals(
            1,
            after(CharmDomain.FORTUNE_COOKIE) {
                used(treat = TreatDomain.STARCH, picked = hand.take(1))
            }.first().grown,
        )
        assertEquals(
            1,
            after(CharmDomain.ALBUM) {
                withCards(cards = listOf(card(0)), areHeld = false)
            }.first().grown,
        )
        val crumbs = climbWith("7M 7P")
            .copy(charms = listOf(OwnedCharmDomain(charm = CharmDomain.TOAST, grown = 1)))
        assertTrue(crumbs.playedFirst(2).first.charms.isEmpty())
    }

    private fun ClimbDomain.played(cards: List<Int>): ClimbDomain {
        val size = cards.size
        return copy(hand = cards).playedFirst(size).first
    }

    private fun beaten(climb: ClimbDomain): ClimbDomain =
        climb.copy(score = climb.here.target).playedFirst(1).first

    private fun pay(climb: ClimbDomain): PayDomain =
        assertIs<StairsPageDomain.Paid>(beaten(climb).page).pay

    private class Case(
        val charm: CharmDomain,
        val plays: String,
        val score: Int,
        val holds: String = "",
        val grown: Int = 0,
        val given: (climb: ClimbDomain) -> ClimbDomain = { it },
    )

    private companion object {
        const val PAIR = "7M 7P"
        const val TWO_PAIR = "7M 7P QW QB"
        const val STRAIGHT = "5M 6P 7W 8B 9M"
        const val FLUSH = "2M 4M 6M 8M TM"
        const val FOUR = "7M 7P 7W 7B"

        val TestedBelow = listOf(
            CharmDomain.DIE,
            CharmDomain.MAGNET,
            CharmDomain.CLOVER,
            CharmDomain.LOOKING_GLASS,
            CharmDomain.SUNGLASSES,
            CharmDomain.WATERING_CAN,
            CharmDomain.OCTOPUS,
            CharmDomain.DUCK,
            CharmDomain.BAT,
            CharmDomain.CHICK,
            CharmDomain.MUG,
            CharmDomain.TOKEN,
            CharmDomain.PAPER_CLIP,
            CharmDomain.ROCKET,
            CharmDomain.MOTHBALL,
            CharmDomain.SHIELD,
            CharmDomain.TEDDY,
            CharmDomain.PRISM,
            CharmDomain.DOORSTOP,
            CharmDomain.TELESCOPE,
            CharmDomain.TIARA,
            CharmDomain.RECEIPT,
            CharmDomain.TEA_TROLLEY,
            CharmDomain.SCOREBOARD,
            CharmDomain.PERISCOPE,
            CharmDomain.SCHOOLBAG,
        )

        val Cases = listOf(
            Case(CharmDomain.WOODEN_SPOON, plays = PAIR, score = 24 * 6),
            Case(CharmDomain.CACTUS_FLOWER, plays = PAIR, score = 24 * 5),
            Case(CharmDomain.TEA_COSY, plays = PAIR, score = 24 * 5),
            Case(CharmDomain.SPARE_BULB, plays = "7W 7P", score = 24 * 5),
            Case(CharmDomain.DUSTPAN, plays = "7B 7P", score = 24 * 5),
            Case(CharmDomain.CANDLE, plays = PAIR, score = 74 * 2),
            Case(CharmDomain.MITTENS, plays = PAIR, score = 24 * 10),
            Case(CharmDomain.SERVANTS_BELL, plays = "7M 7P 7W", score = 51 * 17),
            Case(CharmDomain.STAIR_RUG, plays = STRAIGHT, score = 180 * 4),
            Case(CharmDomain.JAM, plays = FLUSH, score = 155 * 4),
            Case(CharmDomain.ODD_SOCK, plays = PAIR, score = 84 * 2),
            Case(CharmDomain.SLIPPERS, plays = "8M 8P", score = 26 * 10),
            Case(CharmDomain.TOOTH, plays = "AM AP", score = 72 * 12),
            Case(CharmDomain.BOW_TIE, plays = "KM KP", score = 90 * 2),
            Case(CharmDomain.THIMBLE, plays = PAIR, score = 24 * 20),
            Case(CharmDomain.SPRING, plays = PAIR, score = 114 * 2) { it.copy(swaps = 3) },
            Case(CharmDomain.NIGHTCAP, plays = PAIR, score = 24 * 17) { it.copy(swaps = 0) },
            Case(CharmDomain.PARCEL, plays = PAIR, score = 44 * 2) {
                it.copy(pile = it.pile.take(10))
            },
            Case(CharmDomain.FAIRY_LIGHTS, plays = PAIR, score = 24 * 5),
            Case(CharmDomain.RABBIT, plays = PAIR, holds = "5W 9B", score = 24 * 12),
            Case(CharmDomain.TOAST, plays = PAIR, grown = 20, score = 144 * 2),
            Case(CharmDomain.BISCUIT, plays = PAIR, grown = 5, score = 24 * 22),
            Case(CharmDomain.HONEY, plays = PAIR, grown = 2, score = 24 * 5),
            Case(CharmDomain.KEY, plays = "KM KP", score = 50 * 2),
            Case(CharmDomain.RUBBER_BAND, plays = PAIR, score = 38 * 2),
            Case(CharmDomain.DUST_BUNNY, plays = "5M 5P", score = 30 * 2),
            Case(CharmDomain.LAST_GUEST, plays = PAIR, score = 38 * 2) { it.copy(hands = 1) },
            Case(CharmDomain.PEPPER, plays = PAIR, score = 24 * 6) { it.copy(hands = 1) },
            Case(CharmDomain.MUSIC_BOX, plays = PAIR, score = 24 * 6) {
                it.copy(playedHere = listOf(HandKindDomain.PAIR))
            },
            Case(CharmDomain.FAMILY_PORTRAIT, plays = FOUR, score = 88 * 21),
            Case(CharmDomain.OPERA_GLASSES, plays = "KM KP", score = 30 * 4),
            Case(CharmDomain.MOON, plays = PAIR, holds = "QW", score = 24 * 15),
            Case(CharmDomain.EGG_TIMER, plays = STRAIGHT, grown = 1, score = 110 * 4),
            Case(CharmDomain.POLISH, plays = PAIR, grown = 5, score = 24 * 3),
            Case(CharmDomain.OLD_COIN, plays = PAIR, score = 24 * 8) { it.copy(buttons = 12) },
            Case(CharmDomain.JUMBLE_SALE, plays = PAIR, grown = 2, score = 24 * 3),
            Case(CharmDomain.WHALE, plays = PAIR, grown = 3, score = 24 * 6),
            Case(CharmDomain.LADDER, plays = "5M 6P 7W 8B", score = 61 * 4),
            Case(CharmDomain.FROG, plays = "5M 7P 9W JB KM", score = 76 * 4),
            Case(CharmDomain.COLOUR_RUN, plays = "2M 4P 6M 8P TM", score = 65 * 4),
            Case(CharmDomain.HOUSE_PARTY, plays = "7M 7P KW", score = 34 * 2),
            Case(CharmDomain.DUSTER, plays = PAIR, grown = 2, score = 24 * 3),
            Case(CharmDomain.SHOEBOX, plays = PAIR, score = 24 * 10) {
                it.copy(firstDeck = it.deck.size + 2)
            },
            Case(CharmDomain.CROWN, plays = PAIR, holds = "KW KB", score = 108),
            Case(CharmDomain.TWO_SHEETS, plays = PAIR, score = 24 * 4),
            Case(CharmDomain.KNOCKER, plays = "7M 7P 7W", score = 51 * 9),
            Case(CharmDomain.BANISTER, plays = STRAIGHT, score = 70 * 12),
            Case(CharmDomain.HEART, plays = FLUSH, score = 65 * 10),
            Case(CharmDomain.CANDELABRA, plays = FOUR, score = 88 * 28),
            Case(CharmDomain.CUCKOO_CLOCK, plays = PAIR, score = 24 * 8) {
                it.copy(played = mapOf(HandKindDomain.PAIR to 5))
            },
            Case(CharmDomain.CARPET_BAG, plays = PAIR, score = 24 * 4) { it.copy(sneaks = 2) },
            Case(CharmDomain.SEWING_BOX, plays = PAIR, score = 24 * 5) { climb ->
                val (first, others) = climb.deck.partition { it.id in 2..11 }
                climb.copy(deck = first.map { it.copy(trim = TrimDomain.STARCHED) } + others)
            },
            Case(CharmDomain.SLEEPING_DUKE, plays = "KM KP", score = 30 * 8),
            Case(CharmDomain.LODGER, plays = PAIR, score = 24 * 6) {
                it.copy(swappedAway = 45)
            },
            Case(CharmDomain.LARGE_FRIEND, plays = PAIR, score = 38 * 2),
            Case(CharmDomain.UMBRELLA, plays = TWO_PAIR, score = 134 * 2),
            Case(CharmDomain.BRAID, plays = TWO_PAIR, score = 54 * 12),
            Case(CharmDomain.NUTCRACKER, plays = "7M 7P 7W", score = 151 * 3),
            Case(CharmDomain.KITE, plays = STRAIGHT, score = 70 * 16),
            Case(CharmDomain.PAINTBOX, plays = FLUSH, score = 65 * 14),
            Case(CharmDomain.LIPSTICK, plays = "KM KP", score = 30 * 12),
            Case(CharmDomain.TELEPHONE, plays = "4M 4P", score = 38 * 10),
            Case(CharmDomain.BANANA, plays = PAIR, score = 24 * 17),
            // It is worth two buttons itself.
            Case(CharmDomain.CASH_TIN, plays = PAIR, score = 24 * 4),
            Case(CharmDomain.DIARY, plays = PAIR, score = 24 * 8) {
                it.copy(played = mapOf(HandKindDomain.PAIR to 5))
            },
            Case(CharmDomain.FORTUNE_COOKIE, plays = PAIR, grown = 4, score = 24 * 6),
            Case(CharmDomain.RETURN_STAMP, plays = PAIR, grown = 2, score = 24 * 8),
            Case(CharmDomain.SNAIL, plays = "3M 3P", score = 16 * 18),
            Case(CharmDomain.THORN, plays = PAIR, score = 74 * 2),
            Case(CharmDomain.TEASPOON, plays = PAIR, score = 24 * 9),
            Case(CharmDomain.NOODLES, plays = PAIR, grown = 100, score = 24 * 4),
            Case(CharmDomain.ALBUM, plays = PAIR, grown = 2, score = 24 * 3),
            Case(CharmDomain.TROUSERS, plays = PAIR, grown = 3, score = 24 * 8),
            Case(CharmDomain.SAFE, plays = PAIR, score = 48 * 2) { it.copy(buttons = 12) },
            Case(CharmDomain.SODA, plays = PAIR, grown = 10, score = 38 * 2),
            Case(CharmDomain.ROCKING_HORSE, plays = PAIR, holds = "2W", score = 108) { climb ->
                climb.changed(2) { it.copy(trim = TrimDomain.COSY) }
            },
            Case(CharmDomain.DISCO_BALL, plays = PAIR, grown = 3, score = 24 * 8),
        )
    }
}
