package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandValueDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroRulesDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain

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

    // For whoever has never played: queens and sevens, and three cards that go with nothing.
    internal val FirstHand = listOf(
        RankDomain.QUEEN to SuitDomain.WICK,
        RankDomain.QUEEN to SuitDomain.PIP,
        RankDomain.SEVEN to SuitDomain.MOSS,
        RankDomain.SEVEN to SuitDomain.BRAM,
        RankDomain.KING to SuitDomain.MOSS,
        RankDomain.TEN to SuitDomain.BRAM,
        RankDomain.FIVE to SuitDomain.PIP,
        RankDomain.THREE to SuitDomain.WICK,
    )

    // What a score has to reach on the first stair of each floor.
    private val FloorTargets = listOf(250, 650, 1_600, 4_000, 8_500, 15_000, 26_000, 38_000)
    private val SteepTargets = listOf(250, 800, 2_200, 6_000, 13_000, 25_000, 43_000, 65_000)
    private val SteeperTargets = listOf(
        250, 1_000, 3_000, 8_500, 20_000, 40_000, 70_000, 110_000,
    )

    // Whoever has points and multiplier split evenly has to reach this many times as much.
    const val FAIR_FACTOR = 2

    // The three stairs of a floor, as hundredths of its target.
    val StepParts = listOf(100, 150, 200)

    // The first floor of the attic asks for this many times the last one of the house, the second
    // for one time more than that of the first, and so on. Nobody goes up for ever.
    const val ATTIC_FACTOR = 3

    val StairPay = listOf(3, 4, 5)
    const val BUTTONS_PER_HAND = 1
    const val INTEREST_PER = 5
    const val MOST_INTEREST = 5

    const val INTEREST_WITH_JAR = 10
    const val INTEREST_WITH_SAFE = 20

    const val CHARMS_FOR_SALE = 3
    const val TREATS_FOR_SALE = 2
    const val LESSONS_FOR_SALE = 2
    const val TREAT_PRICE = 3
    const val LESSON_PRICE = 3
    const val PARCELS_FOR_SALE = 2
    const val LOOK_PRICE = 5
    const val LOOK_PRICE_OFF = 2
    const val ALTERATION_PRICE = 10
    const val RULE_PRICE = 10
    const val SALE = 25
    const val CLEARANCE = 50

    const val STICKERS_ON = 0.3f
    const val STAIRS_BEFORE_FADED = 5
    const val RENTED_PRICE = 1
    const val RENT = 3

    const val TRIMMED_IN_PARCELS = 0.4f
    const val WAXED_IN_PARCELS = 0.2f
    const val ODD_THINGS_IN_PARCELS = 0.006f
    const val GHOSTS_IN_TREATS = 0.2f

    // How much more often ghost notes come to somebody who is a ghost.
    const val GHOSTS_FOR_GHOSTS = 4

    // One time out of this many.
    const val PORCELAIN_BREAKS = 4
    const val CARDS_TAKEN = 2
    const val SMALLER_HAND = 2
    const val FEWER_HANDS = 2
    const val CHARMS_NAPPING = 2

    const val SHORTCUT_BUTTONS = 6
    const val SHORTCUT_LEVELS = 2
    const val SHORTCUT_BIG_PAY = 25
    const val SHORTCUT_CARDS = 3
    const val SHORTCUT_PER_SNEAK = 5

    const val WAX_BUTTONS = 3

    /** What the first stair of a [floor] asks for, with the lowest one 0. */
    fun floorTarget(floor: Int, trouble: TroubleDomain): Int {
        val targets = when {
            trouble >= TroubleDomain.STEEPER -> SteeperTargets
            trouble >= TroubleDomain.STEEP -> SteepTargets
            else -> FloorTargets
        }
        return targets[floor.coerceIn(targets.indices)]
    }

    fun price(parcel: ParcelDomain): Int = when (parcel.size) {
        ParcelSizeDomain.SMALL -> 4
        ParcelSizeDomain.LARGE -> 6
        ParcelSizeDomain.HUGE -> 8
    }

    /** What a finish adds to the price of a charm. */
    fun price(finish: FinishDomain): Int = when (finish) {
        FinishDomain.LACQUERED -> 2
        FinishDomain.GLITTER -> 3
        FinishDomain.RAINBOW, FinishDomain.SEE_THROUGH -> 5
    }

    fun gain(finish: FinishDomain): GainDomain = when (finish) {
        FinishDomain.LACQUERED -> GainDomain(points = 50)
        FinishDomain.GLITTER -> GainDomain(multiplier = 10)
        FinishDomain.RAINBOW -> GainDomain(times = 150)
        FinishDomain.SEE_THROUGH -> GainDomain()
    }

    /** How often a charm for sale has this finish, before any varnish. */
    fun chance(finish: FinishDomain): Float = when (finish) {
        FinishDomain.LACQUERED -> 0.02f
        FinishDomain.GLITTER -> 0.014f
        FinishDomain.RAINBOW, FinishDomain.SEE_THROUGH -> 0.003f
    }

    /** How often a parcel is of this kind, next to the others. */
    fun weight(kind: ParcelKindDomain): Int = when (kind) {
        ParcelKindDomain.CARDS, ParcelKindDomain.TREATS, ParcelKindDomain.LESSONS -> 40
        ParcelKindDomain.CHARMS -> 12
        ParcelKindDomain.GHOSTS -> 6
    }

    fun weight(size: ParcelSizeDomain): Int = when (size) {
        ParcelSizeDomain.SMALL -> 8
        ParcelSizeDomain.LARGE -> 4
        ParcelSizeDomain.HUGE -> 1
    }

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
        HeroDomain.MOSS -> HeroRulesDomain(hands = 5)
        HeroDomain.PIP -> HeroRulesDomain(swaps = 4, buttons = 14)
        HeroDomain.WICK -> HeroRulesDomain(swaps = 2, places = 6, buttons = 6)
        HeroDomain.BRAM -> HeroRulesDomain(faces = false)
        HeroDomain.DUKE -> HeroRulesDomain(isFair = true)
        HeroDomain.GHOST -> HeroRulesDomain(treats = listOf(TreatDomain.POSSESSION))
        HeroDomain.SOCK -> HeroRulesDomain(suits = listOf(SuitDomain.PIP, SuitDomain.BRAM))
        HeroDomain.LANDLORD -> HeroRulesDomain(
            treats = listOf(TreatDomain.ECHO, TreatDomain.HAMPER),
            alterations = 1,
        )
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
