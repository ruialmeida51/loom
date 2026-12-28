package com.eyther.lumbridge.games.upstairs.domain.counting

import com.eyther.lumbridge.games.upstairs.domain.climb.rule
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.WorkingCharm
import com.eyther.lumbridge.games.upstairs.domain.climb.grownBy
import com.eyther.lumbridge.games.upstairs.domain.climb.howMany
import com.eyther.lumbridge.games.upstairs.domain.climb.isRefused
import com.eyther.lumbridge.games.upstairs.domain.climb.kindValue
import com.eyther.lumbridge.games.upstairs.domain.climb.shrunkBy
import com.eyther.lumbridge.games.upstairs.domain.climb.sight
import com.eyther.lumbridge.games.upstairs.domain.climb.working
import com.eyther.lumbridge.games.upstairs.domain.hands.readHand
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardMatchDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountSourceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountStepDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandNeedDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber

private const val FEW_CARDS = 3
private const val SIXTH = 6

// An ace, and then every number is the two before it together.
private val FibonacciRanks = setOf(
    RankDomain.ACE,
    RankDomain.TWO,
    RankDomain.THREE,
    RankDomain.FIVE,
    RankDomain.EIGHT,
)

/**
 * Counts one hand. Always in this order: what the kind of hand is worth, every card that is part
 * of it from left to right, every card still held, and then the charms from left to right. On a
 * card, its own points come first, then its trim, then the charms.
 *
 * @param before the climb just before the hand is played.
 * @param cards at least one, in the order they lie.
 */
internal class HandCounter(
    private val before: ClimbDomain,
    private val cards: List<CardDomain>,
    private val dice: Dice,
) {
    private val rule = before.rule
    private val sight = before.sight(rule)
    private val hand = readHand(cards = cards, sight = sight)

    // What grows does so before it is counted, and what shrinks does so afterwards.
    private val events = events()
    private val grown = before.charms.grownBy(events)
    private val climb = before.copy(charms = grown)
    private val charms: List<WorkingCharm> = climb.working()
    private val counted = hand.counted.filter(sight::counts)
    private val firstFace = counted.firstOrNull(sight::isFace)
    private val steps = mutableListOf<CountStepDomain>()
    private var points = WholeNumber.Zero
    private var multiplier = WholeNumber.Zero
    private var buttons = 0
    private val broken = mutableSetOf<Int>()
    private val learned = mutableMapOf<Int, Int>()
    private val trimmed = mutableMapOf<Int, TrimDomain>()
    private var practised = 0

    fun count(): CountedHandDomain {
        if (!before.isRefused(kind = hand.kind, size = cards.size, rule = rule)) {
            countKind()
            for (charm in charms) practise(charm)
            for (card in counted) repeat(timesCounted(card)) { countCard(card) }
            for (card in held()) repeat(timesHeld(card)) { countHeld(card) }
            for (charm in charms) countCharm(charm)
            if (StairsTuning.hero(before.hero).isFair) split()
            // Last, because half of only one side would hardly change a fair split.
            halve()
        }
        return CountedHandDomain(
            hand = hand,
            cards = cards,
            steps = steps,
            score = worth(points = points, multiplier = multiplier),
            charms = grown.shrunkBy(events),
            buttons = buttons,
            broken = broken,
            learned = learned,
            trimmed = trimmed,
            practised = practised,
        )
    }

    private fun events(): List<GrowthEventDomain> = buildList {
        add(GrowthEventDomain.HAND)
        if (HandKindDomain.STRAIGHT in hand.holds) add(GrowthEventDomain.STRAIGHT)
        if (HandKindDomain.TWO_PAIR in hand.holds) add(GrowthEventDomain.HAND_WITH_TWO_PAIR)
        val faces = hand.counted.any(sight::isFace)
        val seen = if (faces) {
            GrowthEventDomain.HAND_WITH_FACES
        } else {
            GrowthEventDomain.HAND_WITHOUT_FACES
        }
        add(seen)
    }

    private fun countKind() {
        val value = before.kindValue(kind = hand.kind, rule = rule)
        add(
            source = CountSourceDomain.Hand,
            gain = GainDomain(points = value.points, multiplier = value.multiplier),
        )
    }

    // Before any card, so that this very hand is already worth more.
    private fun practise(charm: WorkingCharm) {
        val effect = charm.effect
        if (effect !is CharmEffectDomain.MayPractise || !happens(effect.chance)) return
        val lesson = StairsTuning.lesson(hand.kind)
        practised++
        add(
            source = CountSourceDomain.Charm(charm.charm),
            gain = GainDomain(points = lesson.points, multiplier = lesson.multiplier),
        )
    }

    private fun held() = climb.hand.filter { id -> cards.none { it.id == id } }
        .map(climb::card)
        .filter(sight::counts)

    private fun timesCounted(card: CardDomain): Int {
        val again = charms.sumOf { charm ->
            val effect = charm.effect
            if (effect is CharmEffectDomain.CountAgain && isMet(effect.needs) &&
                matches(card = card, match = effect.cards)
            ) {
                effect.times
            } else {
                0
            }
        }
        return 1 + again + sealed(card) + if (card.trim == TrimDomain.HAUNTED) 1 else 0
    }

    private fun timesHeld(card: CardDomain): Int {
        val again = charms.sumOf { charm ->
            val effect = charm.effect
            if (effect is CharmEffectDomain.HeldAgain) effect.times else 0
        }
        return 1 + again + sealed(card)
    }

    private fun sealed(card: CardDomain): Int = if (card.wax == WaxDomain.RED) 1 else 0

    private fun countCard(card: CardDomain) {
        val source = CountSourceDomain.Card(card.id)
        add(source = source, gain = GainDomain(points = card.rank.points + card.learned))
        val trim = card.trim
        if (trim != null && trim != TrimDomain.COSY) {
            add(source = source, gain = StairsTuning.gain(trim))
        }
        if (trim == TrimDomain.PORCELAIN && happens(StairsTuning.PORCELAIN_BREAKS)) {
            broken += card.id
        }
        card.finish?.let { add(source = source, gain = StairsTuning.gain(it)) }
        if (card.wax == WaxDomain.GOLD) {
            add(source = source, gain = GainDomain(buttons = StairsTuning.WAX_BUTTONS))
        }
        for (charm in charms) {
            val from = CountSourceDomain.Charm(charm = charm.charm, card = card.id)
            when (val effect = charm.effect) {
                is CharmEffectDomain.EachCounted ->
                    if (matches(card = card, match = effect.cards) && happens(effect.chance)) {
                        add(source = from, gain = effect.gain)
                    }
                is CharmEffectDomain.TrimsFaces ->
                    if (sight.isFace(card)) trimmed[card.id] = effect.trim
                is CharmEffectDomain.Teaches -> {
                    learned[card.id] = (learned[card.id] ?: 0) + effect.points
                    add(source = from, gain = GainDomain(points = effect.points))
                }
                else -> Unit
            }
        }
    }

    private fun countHeld(card: CardDomain) {
        if (card.trim == TrimDomain.COSY) {
            add(
                source = CountSourceDomain.Card(card.id),
                gain = StairsTuning.gain(TrimDomain.COSY),
            )
        }
        for (charm in charms) {
            val effect = charm.effect
            if (effect is CharmEffectDomain.EachHeld &&
                matches(card = card, match = effect.cards)
            ) {
                add(
                    source = CountSourceDomain.Charm(charm = charm.charm, card = card.id),
                    gain = effect.gain,
                )
            }
        }
    }

    // What its finish adds comes before the charm itself, and what it multiplies by comes after.
    private fun countCharm(charm: WorkingCharm) {
        val source = CountSourceDomain.Charm(charm.charm)
        val finish = charm.finish?.let(StairsTuning::gain) ?: GainDomain()
        add(source = source, gain = finish.copy(times = WHOLE))
        val gain = when (val effect = charm.effect) {
            is CharmEffectDomain.WholeHand -> if (isMet(effect.needs)) {
                effect.gain.many(
                    climb.copy(buttons = climb.buttons + buttons)
                        .howMany(per = effect.per, grown = charm.grown, kind = hand.kind),
                )
            } else {
                GainDomain()
            }
            is CharmEffectDomain.LowestHeld -> {
                val lowest = held().minByOrNull { it.rank }
                GainDomain(multiplier = (lowest?.rank?.points ?: 0) * effect.times)
            }
            is CharmEffectDomain.AnyMultiplier ->
                GainDomain(multiplier = dice.below(effect.most + 1))
            else -> GainDomain()
        }
        add(source = source, gain = gain)
        add(source = source, gain = GainDomain(times = finish.times))
    }

    private fun split() {
        val middle = (points * WHOLE + multiplier) / (2 * WHOLE)
        points = middle
        multiplier = middle * WHOLE
        steps += CountStepDomain(
            source = CountSourceDomain.Fairness,
            gain = GainDomain(),
            points = points,
            multiplier = multiplier,
        )
    }

    private fun halve() {
        val halved = rule == RuleDomain.FIRST_HAND_HALVED && climb.playedHere.isEmpty()
        if (halved) {
            add(
                source = CountSourceDomain.Rule(RuleDomain.FIRST_HAND_HALVED),
                gain = GainDomain(times = WHOLE / 2),
            )
        }
    }

    private fun matches(card: CardDomain, match: CardMatchDomain): Boolean = when (match) {
        CardMatchDomain.ANY -> true
        CardMatchDomain.MOSS -> sight.isSuit(card = card, suit = SuitDomain.MOSS)
        CardMatchDomain.PIP -> sight.isSuit(card = card, suit = SuitDomain.PIP)
        CardMatchDomain.WICK -> sight.isSuit(card = card, suit = SuitDomain.WICK)
        CardMatchDomain.BRAM -> sight.isSuit(card = card, suit = SuitDomain.BRAM)
        CardMatchDomain.FACES -> sight.isFace(card)
        CardMatchDomain.ODD -> sight.isOdd(card)
        CardMatchDomain.EVEN -> sight.isEven(card)
        CardMatchDomain.SMALL -> sight.isSmall(card)
        CardMatchDomain.ACES -> card.rank == RankDomain.ACE
        CardMatchDomain.KINGS -> card.rank == RankDomain.KING
        CardMatchDomain.QUEENS -> card.rank == RankDomain.QUEEN
        CardMatchDomain.KINGS_AND_QUEENS ->
            card.rank == RankDomain.KING || card.rank == RankDomain.QUEEN
        CardMatchDomain.FIRST -> card == counted.firstOrNull()
        CardMatchDomain.FIRST_FACE -> card == firstFace
        CardMatchDomain.FIBONACCI -> card.rank in FibonacciRanks
        CardMatchDomain.TENS_AND_FOURS ->
            card.rank == RankDomain.TEN || card.rank == RankDomain.FOUR
        CardMatchDomain.GILDED -> card.trim == TrimDomain.GILDED
    }

    private fun isMet(needs: HandNeedDomain): Boolean {
        val holds = needs.holds
        return when (needs) {
            HandNeedDomain.THREE_CARDS_AT_MOST -> cards.size <= FEW_CARDS
            HandNeedDomain.LAST_HAND -> climb.hands == 1
            HandNeedDomain.KIND_AGAIN -> hand.kind in climb.playedHere
            HandNeedDomain.ALL_SUITS -> hasEverySuit()
            HandNeedDomain.NO_SWAPS_LEFT -> climb.swaps == 0
            HandNeedDomain.EVERY_SIXTH_HAND -> (climb.handsPlayed + 1) % SIXTH == 0
            else -> holds == null || holds in hand.holds
        }
    }

    // A patchwork card stands in for any suit that is missing.
    private fun hasEverySuit(): Boolean {
        val patchwork = counted.count { it.trim == TrimDomain.PATCHWORK }
        val suits = counted.filter { it.trim != TrimDomain.PATCHWORK }.distinctBy { it.suit }.size
        return suits + patchwork >= SuitDomain.entries.size
    }

    // One time out of [outOf], or twice as often with better luck.
    private fun happens(outOf: Int): Boolean {
        if (outOf == 1) return true
        val lucky = if (BendDomain.BETTER_LUCK in sight.bends) 2 else 1
        return dice.below(outOf) < lucky
    }

    private fun add(source: CountSourceDomain, gain: GainDomain) {
        if (gain.isNothing) return
        points += gain.points
        multiplier = (multiplier + wholeNumber(gain.multiplier) * WHOLE) * gain.times / WHOLE
        buttons += gain.buttons
        steps += CountStepDomain(
            source = source,
            gain = gain,
            points = points,
            multiplier = multiplier,
        )
    }
}
