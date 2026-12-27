package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsBot.Skill
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.bestPick
import com.eyther.lumbridge.games.upstairs.domain.climb.canSwap
import com.eyther.lumbridge.games.upstairs.domain.climb.canUse
import com.eyther.lumbridge.games.upstairs.domain.climb.drawn
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.counting.HandCounter
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain

private const val MOST = 5
private const val SAMPLES = 10

/** Decides which cards to play, and which to swap away first. */
internal class HandChooser(private val skill: Skill) {

    fun play(stairs: StairsClimb) {
        stairs.climb.treats.forEach { useTreat(stairs, it) }
        val climb = stairs.climb
        if (skill == Skill.CARELESS) {
            stairs.onPlayed(climb.sorted(climb.bestPick().ifEmpty { climb.hand.take(1) }))
            return
        }
        val best = climb.best()
        val swap = if (climb.canSwap) climb.swapWorthIt(best) else null
        if (swap == null) stairs.onPlayed(climb.sorted(best.first)) else stairs.onSwapped(swap)
    }

    private fun ClimbDomain.swapWorthIt(best: Pair<List<Int>, Double>): List<Int>? {
        val left = 1.0 - score.partOf(here.target)
        if (best.second >= left / hands * EASY) return null
        val options = keeps().map { keep -> hand.filter { it !in keep }.weakest(this) }
            .filter { it.isNotEmpty() }
            .distinct()
        if (skill == Skill.SENSIBLE) return options.firstOrNull()
        val chosen = options.maxByOrNull { expected(it) } ?: return null
        return if (expected(chosen) > best.second * WORTH_A_SWAP) chosen else null
    }

    private fun ClimbDomain.expected(away: List<Int>): Double {
        val dice = Dice(luck)
        return (0 until SAMPLES).sumOf {
            val guess = copy(hand = hand - away.toSet(), pile = dice.shuffle(pile)).drawn()
            guess.best().second
        } / SAMPLES
    }

    // What might become something: cards alike first, then a suit, then a run.
    private fun ClimbDomain.keeps(): List<List<Int>> {
        val cards = hand.map(::card)
        val alike = cards.groupBy { it.rank }.values.filter { it.size > 1 }.flatten()
        val suit = cards.groupBy { it.suit }.values.maxByOrNull { it.size }.orEmpty()
        val run = (2..10).map { from -> run(cards = cards, from = from) }.maxBy { it.size }
        val high = cards.sortedByDescending { it.rank }.take(MOST - 2)
        val best = when {
            suit.size >= 4 -> suit
            alike.isNotEmpty() -> alike
            suit.size >= 3 -> suit
            else -> high
        }
        return listOf(best, alike, suit, run, high).map { keep -> keep.map { it.id } }.distinct()
    }

    private fun useTreat(
        stairs: StairsClimb,
        treat: TreatDomain,
    ) {
        val climb = stairs.climb
        val picked = climb.picksFor(treat)
        if (climb.isGood(treat) && climb.canUse(treat = treat, picked = picked.size)) {
            stairs.onTreatUsed(treat = treat, picked = picked)
        }
    }

    private companion object {
        const val EASY = 0.9
        const val WORTH_A_SWAP = 1.05
    }
}

/** The cards that count for the most right now, charms and all, and how much of the stair it is. */
internal fun ClimbDomain.best(): Pair<List<Int>, Double> = likely()
    .map { picked -> picked to worth(sorted(picked)) }
    .maxBy { it.second }

internal fun ClimbDomain.worth(picked: List<Int>): Double =
    HandCounter(before = this, cards = picked.map(::card), dice = Dice(luck)).count()
        .score.partOf(here.target).toDouble()

internal fun ClimbDomain.sorted(picked: List<Int>): List<Int> =
    picked.sortedByDescending { card(it).rank }

private fun run(cards: List<CardDomain>, from: Int): List<CardDomain> {
    val places = from until from + MOST
    val low = if (from == 2) cards.filter { it.rank == RankDomain.ACE }.take(1) else emptyList()
    return (cards.filter { it.rank.place in places } + low).distinctBy { it.rank }.take(MOST)
}

// Everything that is alike, in a suit or in a run, instead of every way to pick five of eight.
private fun ClimbDomain.likely(): List<List<Int>> {
    val cards = hand.map(::card).sortedByDescending { it.rank }
    val groups = cards.groupBy { it.rank }.values.map { it.take(MOST) }
    val alike = groups + groups.flatMap { first ->
        groups.filter { it != first && it.size > 1 && first.size > 1 }
            .map { second -> first.take(3) + second.take(2) }
    }
    val suits = cards.groupBy { it.suit }.values.map { it.take(MOST) }
    val runs = (2..10).map { from -> run(cards = cards, from = from) }
    val bare = (alike + suits + runs).filter { it.isNotEmpty() }.distinct()
    // Cards that do nothing are put away with the hand.
    val padded = bare.filter { it.size < MOST }.map { picked ->
        picked + cards.filter { it !in picked }.takeLast(MOST - picked.size)
    }
    return (bare + padded).map { picked -> picked.map { it.id } }
}

/** The held cards that [treat] is best used on. */
internal fun ClimbDomain.picksFor(treat: TreatDomain): List<Int> {
    if (hand.isEmpty()) return emptyList()
    val favourites = best().first
    val junk = hand.filter { it !in favourites }.weakest(this)
    return when (val effect = treat.effect) {
        is TreatEffectDomain.Removes -> junk.take(effect.cards)
        is TreatEffectDomain.MakesTwins -> favourites.take(1) + junk.take(1)
        else -> favourites.take(effect.cards)
    }
}

/** Whether it is worth what it takes. */
internal fun ClimbDomain.isGood(treat: TreatDomain): Boolean = when (treat.effect) {
    is TreatEffectDomain.Possesses -> charms.size == 1
    is TreatEffectDomain.FindsCharm -> treat.effect.cards == 0 && (!treat.isGhostly || buttons < 12)
    is TreatEffectDomain.PaysForCharms -> charms.size > 2
    is TreatEffectDomain.DoublesButtons -> buttons > 5
    is TreatEffectDomain.MakesOneRank, is TreatEffectDomain.MakesOneSuit,
    is TreatEffectDomain.Burns -> false
    else -> true
}

private fun List<Int>.weakest(climb: ClimbDomain) =
    sortedBy { climb.card(it).rank }.take(MOST)
