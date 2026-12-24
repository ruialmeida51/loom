package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.hands.CardSight
import com.eyther.lumbridge.games.upstairs.domain.hands.readHand
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandGlanceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandValueDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber

private const val EVERY_CARD = 5

internal val ClimbDomain.sight: CardSight get() = sight(rule)

internal fun ClimbDomain.sight(rule: RuleDomain?): CardSight =
    CardSight(bends = bends(), rule = rule, ignored = ignored)

/** What a kind of hand is worth at [level], as the hands page tells it. */
fun handValue(kind: HandKindDomain, level: Int): HandValueDomain {
    val first = StairsTuning.value(kind)
    val lesson = StairsTuning.lesson(kind)
    return HandValueDomain(
        points = first.points + lesson.points * (level - 1),
        multiplier = first.multiplier + lesson.multiplier * (level - 1),
    )
}

/** What a kind of hand is worth to this climb under [rule]. */
internal fun ClimbDomain.kindValue(kind: HandKindDomain, rule: RuleDomain?): HandValueDomain {
    val value = handValue(kind = kind, level = level(kind))
    return if (rule == RuleDomain.HALF_VALUE) {
        HandValueDomain(
            points = value.points / 2,
            multiplier = (value.multiplier / 2).coerceAtLeast(1),
        )
    } else {
        value
    }
}

/** Whether [rule] makes a hand of this [kind] and of this many cards worth nothing now. */
internal fun ClimbDomain.isRefused(kind: HandKindDomain, size: Int, rule: RuleDomain?): Boolean =
    when (rule) {
        RuleDomain.NO_KIND_TWICE -> kind in playedHere
        RuleDomain.ONE_KIND_ONLY -> playedHere.isNotEmpty() && playedHere.first() != kind
        RuleDomain.FIVE_CARDS_ONLY -> size < EVERY_CARD
        else -> false
    }

/** Cards that lie face down. */
fun ClimbDomain.isHidden(card: CardDomain): Boolean =
    rule == RuleDomain.FACES_HIDDEN && card.rank.isFace

/** The hand as it lies, by value or by suit. Cards that are face down stay at the end. */
fun ClimbDomain.handInOrder(bySuit: Boolean): List<CardDomain> {
    val (hidden, seen) = hand.map(::card).partition(::isHidden)
    val byValue = compareByDescending<CardDomain> { it.rank }.thenBy { it.suit }
    val order = if (bySuit) compareBy<CardDomain> { it.suit }.then(byValue) else byValue
    return seen.sortedWith(order) + hidden
}

/** Cards that add nothing on this stair. */
fun ClimbDomain.isIgnored(card: CardDomain): Boolean = !sight.counts(card)

/** What the cards [picked] would make. Null when there are none. */
fun ClimbDomain.glance(picked: List<Int>): HandGlanceDomain? =
    glance(picked = picked, rule = rule, sight = sight)

private fun ClimbDomain.glance(
    picked: List<Int>,
    rule: RuleDomain?,
    sight: CardSight,
): HandGlanceDomain? {
    if (picked.isEmpty()) return null
    val cards = picked.map(::card)
    val hidden = rule == RuleDomain.FACES_HIDDEN && cards.any { it.rank.isFace }
    if (hidden) return HandGlanceDomain(kind = null)
    val hand = readHand(cards = cards, sight = sight)
    val counted = hand.counted.map { it.id }.toSet()
    if (isRefused(kind = hand.kind, size = cards.size, rule = rule)) {
        return HandGlanceDomain(kind = hand.kind, counted = counted, refused = rule)
    }
    val value = kindValue(kind = hand.kind, rule = rule)
    val points = hand.counted.filter(sight::counts).sumOf { it.rank.points + it.learned }
    return HandGlanceDomain(
        kind = hand.kind,
        counted = counted,
        points = wholeNumber(value.points + points),
        multiplier = wholeNumber(value.multiplier),
    )
}

/** The cards to pick for the most, going only by what a glance shows. */
fun ClimbDomain.bestPick(): List<Int> {
    val rule = rule
    val sight = sight(rule)
    val seen = hand.filterNot { isHidden(card(it)) }
    return picks(seen).maxWithOrNull(
        compareBy<List<Int>> { picked ->
            val glance = glance(picked = picked, rule = rule, sight = sight)
            if (glance == null) WholeNumber.Zero else glance.points * glance.multiplier
        }.thenBy { -it.size },
    ).orEmpty()
}

/** Every way to pick from one to five of [cards]. */
internal fun picks(cards: List<Int>): List<List<Int>> {
    var picks = listOf(emptyList<Int>())
    for (card in cards) {
        picks = picks + picks.filter { it.size < StairsTuning.MOST_PICKED }.map { it + card }
    }
    return picks.drop(1)
}
