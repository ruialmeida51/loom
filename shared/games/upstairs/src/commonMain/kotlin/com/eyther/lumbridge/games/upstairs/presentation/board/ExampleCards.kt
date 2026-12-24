package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain

private const val CARDS = 5
private val Suits = listOf(
    HeroDomain.PIP,
    HeroDomain.MOSS,
    HeroDomain.WICK,
    HeroDomain.BRAM,
    HeroDomain.PIP,
)

/** Five cards that make a kind of hand, the ones that count first. */
internal data class ExampleCards(val cards: List<CardDomain>, val counts: Int)

internal val HandKindDomain.example: ExampleCards
    get() = when (this) {
        HandKindDomain.HIGH_CARD -> example(places = listOf(13, 11, 8, 4, 2), counts = 1)
        HandKindDomain.PAIR -> example(places = listOf(12, 12, 9, 5, 2), counts = 2)
        HandKindDomain.TWO_PAIR -> example(places = listOf(9, 9, 4, 4, 6), counts = 4)
        HandKindDomain.THREE_ALIKE -> example(places = listOf(7, 7, 7, 11, 3), counts = 3)
        HandKindDomain.STRAIGHT -> example(listOf(5, 6, 7, 8, 9))
        HandKindDomain.FLUSH -> example(places = listOf(14, 11, 8, 6, 3), oneSuit = true)
        HandKindDomain.FULL_HOUSE -> example(listOf(7, 7, 7, 12, 12))
        HandKindDomain.FOUR_ALIKE -> example(places = listOf(13, 13, 13, 13, 3), counts = 4)
        HandKindDomain.STRAIGHT_FLUSH ->
            example(places = listOf(5, 6, 7, 8, 9), oneSuit = true)
        HandKindDomain.FIVE_ALIKE -> example(listOf(14, 14, 14, 14, 14))
        HandKindDomain.FULL_FLUSH ->
            example(places = listOf(8, 8, 8, 13, 13), oneSuit = true)
        HandKindDomain.FIVE_THE_SAME ->
            example(places = listOf(14, 14, 14, 14, 14), oneSuit = true)
    }

private fun example(
    places: List<Int>,
    counts: Int = CARDS,
    oneSuit: Boolean = false,
) = ExampleCards(
    cards = places.mapIndexed { index, place ->
        CardDomain(
            id = index,
            rank = RankDomain.entries.first { it.place == place },
            suit = if (oneSuit) HeroDomain.MOSS else Suits[index],
        )
    },
    counts = counts,
)
