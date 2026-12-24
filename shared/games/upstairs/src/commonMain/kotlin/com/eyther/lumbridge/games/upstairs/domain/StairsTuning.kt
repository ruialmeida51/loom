package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandValueDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroRulesDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain

/**
 * Every number that decides how hard a climb is. What a charm or a treat does is in its catalogue.
 * StairsBalanceTest says what the numbers come to.
 */
object StairsTuning {
    const val FLOORS = 8
    const val STAIRS_PER_FLOOR = 3
    const val STAIRS = FLOORS * STAIRS_PER_FLOOR

    const val HAND_SIZE = 8
    const val MOST_PICKED = 5
    const val TREAT_PLACES = 2

    // What a score has to reach on the first stair of each floor.
    val FloorTargets = listOf(230, 750, 1_800, 4_400, 8_800, 15_000, 21_000, 29_500)

    // The three stairs of a floor, as hundredths of its target.
    val StepParts = listOf(100, 150, 200)

    // The first floor of the attic asks for this many times the last one of the house, the second
    // for one time more than that of the first, and so on. Nobody goes up for ever.
    const val ATTIC_FACTOR = 3

    val StairPay = listOf(3, 4, 5)
    const val BUTTONS_PER_HAND = 1
    const val INTEREST_PER = 5
    const val MOST_INTEREST = 5

    const val CHARMS_FOR_SALE = 3
    const val TREATS_FOR_SALE = 2
    const val LESSONS_FOR_SALE = 2
    const val TREAT_PRICE = 3
    const val LESSON_PRICE = 3
    const val LOOK_PRICE = 4

    // One time out of this many.
    const val PORCELAIN_BREAKS = 4
    const val CARDS_TAKEN = 2
    const val SMALLER_HAND = 2
    const val FEWER_HANDS = 2
    const val CHARMS_NAPPING = 2

    const val SHORTCUT_BUTTONS = 6
    const val SHORTCUT_LEVELS = 2

    fun price(rarity: RarityDomain): Int = when (rarity) {
        RarityDomain.COMMON -> 5
        RarityDomain.UNCOMMON -> 7
        RarityDomain.RARE -> 9
        RarityDomain.ODD -> 14
    }

    /** How often one is on the table, next to the others. */
    fun weight(rarity: RarityDomain): Int = when (rarity) {
        RarityDomain.COMMON -> 700
        RarityDomain.UNCOMMON -> 250
        RarityDomain.RARE -> 50
        RarityDomain.ODD -> 5
    }

    /** What a big stair asks for next to its usual target, in hundredths. */
    fun targetPart(rule: RuleDomain): Int = when (rule) {
        RuleDomain.TWO_HANDS -> 60
        RuleDomain.SMALLER_HAND -> 80
        RuleDomain.ONE_KIND_ONLY -> 85
        RuleDomain.HALF_VALUE -> 80
        RuleDomain.MORE_POINTS -> 150
        RuleDomain.CHARMS_NAP -> 65
        RuleDomain.DOUBLE_POINTS -> 145
        else -> 100
    }

    fun hero(hero: HeroDomain): HeroRulesDomain = when (hero) {
        HeroDomain.MOSS -> HeroRulesDomain(hands = 5, swaps = 3, places = 5, buttons = 4)
        HeroDomain.PIP -> HeroRulesDomain(hands = 4, swaps = 4, places = 5, buttons = 14)
        HeroDomain.WICK -> HeroRulesDomain(hands = 4, swaps = 2, places = 6, buttons = 6)
        HeroDomain.BRAM ->
            HeroRulesDomain(hands = 4, swaps = 3, places = 5, buttons = 4, faces = false)
    }

    /** What a kind of hand is worth at level 1. */
    fun value(kind: HandKindDomain): HandValueDomain = when (kind) {
        HandKindDomain.HIGH_CARD -> HandValueDomain(points = 5, multiplier = 1)
        HandKindDomain.PAIR -> HandValueDomain(points = 10, multiplier = 2)
        HandKindDomain.TWO_PAIR -> HandValueDomain(points = 20, multiplier = 2)
        HandKindDomain.THREE_ALIKE -> HandValueDomain(points = 30, multiplier = 3)
        HandKindDomain.STRAIGHT -> HandValueDomain(points = 35, multiplier = 4)
        HandKindDomain.FLUSH -> HandValueDomain(points = 35, multiplier = 4)
        HandKindDomain.FULL_HOUSE -> HandValueDomain(points = 40, multiplier = 5)
        HandKindDomain.FOUR_ALIKE -> HandValueDomain(points = 60, multiplier = 7)
        HandKindDomain.STRAIGHT_FLUSH -> HandValueDomain(points = 100, multiplier = 9)
        HandKindDomain.FIVE_ALIKE -> HandValueDomain(points = 120, multiplier = 12)
        HandKindDomain.FULL_FLUSH -> HandValueDomain(points = 140, multiplier = 14)
        HandKindDomain.FIVE_THE_SAME -> HandValueDomain(points = 160, multiplier = 16)
    }

    /** What every level after the first adds. */
    fun lesson(kind: HandKindDomain): HandValueDomain = when (kind) {
        HandKindDomain.HIGH_CARD -> HandValueDomain(points = 10, multiplier = 1)
        HandKindDomain.PAIR -> HandValueDomain(points = 15, multiplier = 1)
        HandKindDomain.TWO_PAIR -> HandValueDomain(points = 20, multiplier = 1)
        HandKindDomain.THREE_ALIKE -> HandValueDomain(points = 20, multiplier = 2)
        HandKindDomain.STRAIGHT -> HandValueDomain(points = 30, multiplier = 3)
        HandKindDomain.FLUSH -> HandValueDomain(points = 15, multiplier = 2)
        HandKindDomain.FULL_HOUSE -> HandValueDomain(points = 25, multiplier = 2)
        HandKindDomain.FOUR_ALIKE -> HandValueDomain(points = 30, multiplier = 3)
        HandKindDomain.STRAIGHT_FLUSH -> HandValueDomain(points = 40, multiplier = 4)
        HandKindDomain.FIVE_ALIKE -> HandValueDomain(points = 35, multiplier = 3)
        HandKindDomain.FULL_FLUSH -> HandValueDomain(points = 40, multiplier = 4)
        HandKindDomain.FIVE_THE_SAME -> HandValueDomain(points = 50, multiplier = 3)
    }

    /** What a trimmed card adds when it is counted. A cosy one adds it while it is held. */
    fun gain(trim: TrimDomain): GainDomain = when (trim) {
        TrimDomain.STARCHED -> GainDomain(points = 40)
        TrimDomain.SPICED -> GainDomain(multiplier = 5)
        TrimDomain.PORCELAIN -> GainDomain(times = 200)
        TrimDomain.GILDED -> GainDomain(buttons = 2)
        TrimDomain.COSY -> GainDomain(times = 150)
        TrimDomain.PATCHWORK, TrimDomain.HAUNTED -> GainDomain()
    }
}
