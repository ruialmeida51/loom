package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climbWith
import com.eyther.lumbridge.games.upstairs.domain.dealtClimb
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.playedFirst
import com.eyther.lumbridge.games.upstairs.domain.under
import com.eyther.lumbridge.games.upstairs.domain.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlayingStairTest {

    @Test
    fun aHandFillsUpAgainAndNothingIsDealtTwice() {
        val start = dealtClimb(hero = HeroDomain.MOSS, seed = 3)
        val after = start.swapped(start.hand.take(5))

        assertEquals(StairsTuning.HAND_SIZE, after.hand.size)
        assertEquals(start.hand.drop(5) + start.pile.take(5), after.hand)
        assertTrue(after.hand.none { it in after.pile })
        assertEquals(start.swaps - 1, after.swaps)
        assertEquals(5, after.swappedAway)
    }

    @Test
    fun aHandIsNeverPutAwayForNothing() {
        val climb = climbWith("7M 7P").copy(pile = emptyList(), swaps = 3)
        val stairs = StairsClimb(record = StairsRecordDomain(), climb = climb)

        stairs.onSwapped(climb.hand)

        assertEquals(climb, stairs.climb)
        assertFalse(climb.canUse(treat = TreatDomain.PEDAL_BIN, picked = 2))
        assertTrue(climb.canUse(treat = TreatDomain.PEDAL_BIN, picked = 1))
    }

    @Test
    fun aBeatenStairPaysForTheHandsLeftAndForWhatIsSaved() {
        val climb = climbWith("7M 7P").copy(buttons = 23, hands = 4)
        val after = climb.copy(score = climb.here.target).playedFirst(2).first

        val pay = assertIs<StairsPageDomain.Paid>(after.page).pay
        assertEquals(StairsTuning.StairPay.first(), pay.stair)
        assertEquals(3, pay.hands)
        assertEquals(4, pay.interest)
        assertEquals(0, pay.charms)
        assertEquals(1, after.climbed)
        assertEquals(23 + pay.total, after.collected(pay.total).buttons)
    }

    @Test
    fun theClimbIsOverWithTheLastHand() {
        val after = climbWith("2M").copy(hands = 1).playedFirst(1).first

        assertIs<StairsPageDomain.Over>(after.page)
        assertEquals(0, after.climbed)
    }

    @Test
    fun guardsChangeWhatThereIsToPlayWith() {
        val climb = dealtClimb(hero = HeroDomain.MOSS, seed = 11)

        assertEquals(0, climb.on(RuleDomain.NO_SWAPS).swaps)
        assertEquals(2, climb.on(RuleDomain.TWO_HANDS).hands)
        assertEquals(6, climb.on(RuleDomain.SMALLER_HAND).hand.size)
        val taken = climb.on(RuleDomain.CARDS_TAKEN)
        val left = taken.playedFirst(1).first
        assertEquals(8, left.hand.size)
        assertEquals(taken.pile.size - 3, left.pile.size)
        val faces = climb.on(RuleDomain.FACES_HIDDEN)
        assertTrue(faces.deck.all { faces.isHidden(it) == it.rank.isFace })
    }

    @Test
    fun theTollIsPaidPerCardAndNeverEndsAClimb() {
        val climb = climbWith("7M 7P 2W").under(RuleDomain.TOLL)

        assertEquals(7, climb.copy(buttons = 10).playedFirst(3).first.buttons)
        assertEquals(0, climb.copy(buttons = 1).playedFirst(3).first.buttons)
    }

    @Test
    fun theEyeTakesALevelButNeverTheFirst() {
        val climb = climbWith("7M 7P").under(RuleDomain.KINDS_FORGOTTEN)
        val practised = climb.copy(levels = mapOf(HandKindDomain.PAIR to 3))

        assertEquals(2, practised.playedFirst(2).first.level(HandKindDomain.PAIR))
        assertEquals(1, climb.playedFirst(2).first.level(HandKindDomain.PAIR))
    }

    @Test
    fun charmsNapOneAfterTheOther() {
        val charms = arrayOf(CharmDomain.CANDLE, CharmDomain.JAM, CharmDomain.TOOTH)
        val climb = dealtClimb(hero = HeroDomain.MOSS, seed = 11).with(*charms)

        assertEquals(1, climb.on(RuleDomain.CHARM_NAPS).napping.size)
        assertEquals(2, climb.on(RuleDomain.CHARMS_NAP).napping.size)
        assertTrue(climb.startStair().napping.isEmpty())
    }

    @Test
    fun theLandlordChangesHisMind() {
        var climb = dealtClimb(hero = HeroDomain.MOSS, seed = 11).on(RuleDomain.SUIT_CHANGES)
        repeat(3) {
            val next = climb.copy(hands = 5).playedFirst(1).first
            assertNotEquals(climb.ignored, next.ignored)
            climb = next
        }
    }

    @Test
    fun everyRuleComesUpOnceBeforeAnyComesAgain() {
        val rules = (3..24 step 3).map { stairAt(seed = 77, number = it).rule }

        assertEquals(8, rules.filterNotNull().distinct().size)
        assertTrue(rules.dropLast(1).none { checkNotNull(it).last })
        assertTrue(checkNotNull(rules.last()).last)
        assertNull(stairAt(seed = 77, number = 4).rule)
    }

    @Test
    fun theAtticAsksForMoreAndMore() {
        val targets = (1..200 step 3).map { stairAt(seed = 5, number = it).target }

        assertTrue(targets.zipWithNext().all { (below, above) -> above > below })
        assertTrue(targets.last().toString().length > 50)
    }

    @Test
    fun aTapThatComesTooLateDoesNoHarm() {
        val stairs = StairsClimb(
            record = StairsRecordDomain(),
            climb = dealtClimb(hero = HeroDomain.MOSS, seed = 3),
        )
        val before = stairs.climb

        assertNull(stairs.onPlayed(emptyList()))
        assertNull(stairs.onPlayed(before.hand.take(6)))
        assertNull(stairs.onPlayed(before.pile.take(1)))
        stairs.onWentUp()
        stairs.onCollected()
        stairs.onCharmBought(CharmOfferDomain(CharmDomain.CANDLE))
        stairs.onStarted()
        stairs.onParcelLeft()
        stairs.onComplained()
        stairs.onSneaked()
        stairs.onKeptGoing()

        assertEquals(before, stairs.climb)
    }

    private fun ClimbDomain.on(rule: RuleDomain): ClimbDomain = under(rule).startStair()

    @Test
    fun theVeryFirstHandHoldsTwoPairs() {
        val dealt = (1..20).map { seed -> firstHand(record = StairsRecordDomain(), seed = seed) }

        assertTrue(dealt.all { pairsIn(it) == 2 })
    }

    @Test
    fun laterHandsAreLeftToLuck() {
        val record = StairsRecordDomain(hints = setOf(StairsHintDomain.PICK))
        val dealt = (1..20).map { seed -> firstHand(record = record, seed = seed) }

        assertTrue(dealt.map(::pairsIn).distinct().size > 1)
    }

    private fun firstHand(record: StairsRecordDomain, seed: Int): List<CardDomain> {
        val climb = newClimb(hero = HeroDomain.MOSS, seed = seed)
        val stairs = StairsClimb(record = record, climb = climb)
        stairs.onStarted()
        return stairs.climb.hand.map { id -> stairs.climb.deck.first { it.id == id } }
    }

    private fun pairsIn(hand: List<CardDomain>): Int =
        hand.groupingBy { it.rank }.eachCount().count { (_, count) -> count == 2 }
}
