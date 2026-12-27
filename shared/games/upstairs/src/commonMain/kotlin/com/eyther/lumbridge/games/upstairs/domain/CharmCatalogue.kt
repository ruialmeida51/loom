package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardMatchDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandNeedDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain

// What every charm does, with its numbers. Its words are filled in from here.
val CharmDomain.rules: CharmRules get() = Catalogue.getValue(this)

private val Catalogue = CharmDomain.entries.associateWith(::rulesOf)

private fun rulesOf(charm: CharmDomain): CharmRules = when (charm) {
    CharmDomain.WOODEN_SPOON -> common(hand(multiplier = 4))
    CharmDomain.CACTUS_FLOWER -> common(each(CardMatchDomain.MOSS, multiplier = 3))
    CharmDomain.TEA_COSY -> common(each(CardMatchDomain.PIP, multiplier = 3))
    CharmDomain.SPARE_BULB -> common(each(CardMatchDomain.WICK, multiplier = 3))
    CharmDomain.DUSTPAN -> common(each(CardMatchDomain.BRAM, multiplier = 3))
    CharmDomain.CANDLE -> common(hand(HandNeedDomain.A_PAIR, points = 50))
    CharmDomain.MITTENS -> common(hand(HandNeedDomain.A_PAIR, multiplier = 8))
    CharmDomain.SERVANTS_BELL -> common(hand(HandNeedDomain.THREE_ALIKE, multiplier = 14))
    CharmDomain.STAIR_RUG -> common(hand(HandNeedDomain.A_STRAIGHT, points = 110))
    CharmDomain.JAM -> common(hand(HandNeedDomain.A_FLUSH, points = 90))
    CharmDomain.ODD_SOCK -> common(each(CardMatchDomain.ODD, points = 30))
    CharmDomain.SLIPPERS -> common(each(CardMatchDomain.EVEN, multiplier = 4))
    CharmDomain.TOOTH -> common(each(CardMatchDomain.ACES, points = 20, multiplier = 5))
    CharmDomain.BOW_TIE -> common(each(CardMatchDomain.FACES, points = 30))
    CharmDomain.THIMBLE ->
        common(hand(HandNeedDomain.THREE_CARDS_AT_MOST, multiplier = 18))
    CharmDomain.SPRING -> common(hand(per = PerDomain.SWAP_LEFT, points = 30))
    CharmDomain.NIGHTCAP -> common(hand(HandNeedDomain.NO_SWAPS_LEFT, multiplier = 15))
    CharmDomain.PARCEL -> common(hand(per = PerDomain.CARD_IN_PILE, points = 2))
    CharmDomain.DIE -> common(CharmEffectDomain.AnyMultiplier(most = 23))
    CharmDomain.RABBIT -> common(CharmEffectDomain.LowestHeld(times = 2))
    CharmDomain.TOAST -> common(
        effect = hand(per = PerDomain.GROWN, points = 6),
        GrowthDomain(on = GrowthEventDomain.HAND, by = -1),
        starts = 20,
        crumbles = true,
    )
    CharmDomain.BISCUIT -> common(
        effect = hand(per = PerDomain.GROWN, multiplier = 4),
        GrowthDomain(on = GrowthEventDomain.STAIR, by = -1),
        starts = 5,
        crumbles = true,
    )
    CharmDomain.TOKEN -> common(CharmEffectDomain.AfterStair(buttons = 4))
    CharmDomain.MAGNET -> common(each(CardMatchDomain.FACES, chance = 2, buttons = 2))
    CharmDomain.PAPER_CLIP ->
        common(CharmEffectDomain.AfterStair(buttons = 2, per = PerDomain.SWAP_LEFT))
    CharmDomain.MOTHBALL -> common(
        effect = CharmEffectDomain.WorthMore(each = 3),
        GrowthDomain(on = GrowthEventDomain.STAIR, by = 1),
    )
    CharmDomain.OCTOPUS -> common(bends(BendDomain.MORE_CARDS))
    CharmDomain.DUCK -> common(bends(BendDomain.MORE_SWAPS))
    CharmDomain.CHICK -> common(bends(BendDomain.FREE_LOOKS))
    CharmDomain.HONEY -> common(
        effect = hand(per = PerDomain.GROWN, multiplier = 1),
        GrowthDomain(on = GrowthEventDomain.HAND, by = 1),
        GrowthDomain(on = GrowthEventDomain.SWAP, by = -1),
    )
    CharmDomain.MUG -> common(bends(bend = BendDomain.MAY_OWE, amount = 15))
    CharmDomain.KEY -> uncommon(CharmEffectDomain.CountAgain(CardMatchDomain.FACES))
    CharmDomain.RUBBER_BAND ->
        uncommon(CharmEffectDomain.CountAgain(cards = CardMatchDomain.FIRST, times = 2))
    CharmDomain.DUST_BUNNY -> uncommon(CharmEffectDomain.CountAgain(CardMatchDomain.SMALL))
    CharmDomain.LAST_GUEST -> uncommon(
        CharmEffectDomain.CountAgain(
            cards = CardMatchDomain.ANY,
            needs = HandNeedDomain.LAST_HAND,
        ),
    )
    CharmDomain.PEPPER -> uncommon(hand(HandNeedDomain.LAST_HAND, times = 300))
    CharmDomain.MUSIC_BOX -> uncommon(hand(HandNeedDomain.KIND_AGAIN, times = 300))
    CharmDomain.FAMILY_PORTRAIT -> uncommon(hand(HandNeedDomain.ALL_SUITS, times = 300))
    CharmDomain.OPERA_GLASSES -> uncommon(each(CardMatchDomain.FIRST_FACE, times = 200))
    CharmDomain.MOON -> uncommon(held(CardMatchDomain.QUEENS, multiplier = 13))
    CharmDomain.FAIRY_LIGHTS -> uncommon(hand(per = PerDomain.CHARM, multiplier = 3))
    CharmDomain.EGG_TIMER -> uncommon(
        effect = hand(per = PerDomain.GROWN, points = 20),
        GrowthDomain(on = GrowthEventDomain.STRAIGHT, by = 1),
    )
    CharmDomain.POLISH -> uncommon(
        effect = hand(per = PerDomain.GROWN, times = 110),
        GrowthDomain(on = GrowthEventDomain.PRACTICE, by = 1),
    )
    CharmDomain.OLD_COIN -> uncommon(hand(per = PerDomain.FIVE_BUTTONS, multiplier = 3))
    CharmDomain.JUMBLE_SALE -> uncommon(
        effect = hand(per = PerDomain.GROWN, times = 125),
        GrowthDomain(on = GrowthEventDomain.CHARM_SOLD, by = 1),
    )
    CharmDomain.WHALE -> uncommon(
        effect = hand(per = PerDomain.GROWN, multiplier = 1),
        GrowthDomain(on = GrowthEventDomain.HAND_WITHOUT_FACES, by = 1),
        GrowthDomain(on = GrowthEventDomain.HAND_WITH_FACES, by = null),
    )
    CharmDomain.LADDER -> uncommon(bends(BendDomain.FOUR_ARE_ENOUGH))
    CharmDomain.FROG -> uncommon(bends(BendDomain.STRAIGHTS_JUMP))
    CharmDomain.COLOUR_RUN -> uncommon(bends(BendDomain.SUITS_MIX))
    CharmDomain.HOUSE_PARTY -> uncommon(bends(BendDomain.ALL_COUNT))
    CharmDomain.SUNGLASSES -> uncommon(bends(BendDomain.ALL_FACES))
    CharmDomain.WATERING_CAN -> uncommon(CharmEffectDomain.Teaches(points = 5))
    CharmDomain.ROCKET -> uncommon(
        effect = CharmEffectDomain.AfterStair(buttons = 1, per = PerDomain.GROWN),
        GrowthDomain(on = GrowthEventDomain.BIG_STAIR, by = 2),
        starts = 1,
    )
    CharmDomain.BAT -> uncommon(bends(BendDomain.MORE_HANDS))
    CharmDomain.DUSTER -> uncommon(
        effect = hand(per = PerDomain.GROWN, times = 125),
        GrowthDomain(on = GrowthEventDomain.CARD_GONE, by = 1),
    )
    CharmDomain.CLOVER -> uncommon(bends(BendDomain.BETTER_LUCK))
    CharmDomain.SHOEBOX -> uncommon(hand(per = PerDomain.CARD_GONE, multiplier = 4))
    CharmDomain.LOOKING_GLASS -> rare(CharmEffectDomain.CopiesNext)
    CharmDomain.CROWN -> rare(held(CardMatchDomain.KINGS, times = 150))
    CharmDomain.TWO_SHEETS -> rare(hand(HandNeedDomain.A_PAIR, times = 200))
    CharmDomain.KNOCKER -> rare(hand(HandNeedDomain.THREE_ALIKE, times = 300))
    CharmDomain.BANISTER -> rare(hand(HandNeedDomain.A_STRAIGHT, times = 300))
    CharmDomain.HEART -> rare(hand(HandNeedDomain.A_FLUSH, times = 250))
    CharmDomain.CANDELABRA -> rare(hand(HandNeedDomain.FOUR_ALIKE, times = 400))
    CharmDomain.SHIELD -> rare(bends(BendDomain.NO_RULES))
    CharmDomain.TEDDY -> rare(bends(bend = BendDomain.SECOND_CHANCE, amount = 25))
    CharmDomain.CUCKOO_CLOCK -> rare(hand(HandNeedDomain.EVERY_SIXTH_HAND, times = 400))
    CharmDomain.CARPET_BAG -> rare(hand(per = PerDomain.SNEAK, times = 150))
    CharmDomain.SEWING_BOX -> rare(hand(per = PerDomain.TRIMMED_CARD, times = 115))
    CharmDomain.SLEEPING_DUKE -> odd(each(CardMatchDomain.KINGS_AND_QUEENS, times = 200))
    CharmDomain.LODGER -> odd(hand(per = PerDomain.TWENTY_SWAPPED, times = 200))
    CharmDomain.LARGE_FRIEND -> odd(CharmEffectDomain.CountAgain(CardMatchDomain.ANY))
    CharmDomain.UMBRELLA -> common(hand(HandNeedDomain.TWO_PAIR, points = 80))
    CharmDomain.BRAID -> common(hand(HandNeedDomain.TWO_PAIR, multiplier = 10))
    CharmDomain.NUTCRACKER -> common(hand(HandNeedDomain.THREE_ALIKE, points = 100))
    CharmDomain.KITE -> common(hand(HandNeedDomain.A_STRAIGHT, multiplier = 12))
    CharmDomain.PAINTBOX -> common(hand(HandNeedDomain.A_FLUSH, multiplier = 10))
    CharmDomain.LIPSTICK -> common(each(CardMatchDomain.FACES, multiplier = 5))
    CharmDomain.TELEPHONE ->
        common(each(CardMatchDomain.TENS_AND_FOURS, points = 10, multiplier = 4))
    CharmDomain.BANANA -> common(effect = hand(multiplier = 15), breaks = 6)
    CharmDomain.CASH_TIN ->
        common(hand(per = PerDomain.BUTTON_OF_CHARM_WORTH, multiplier = 1))
    CharmDomain.DIARY -> common(hand(per = PerDomain.TIME_KIND_PLAYED, multiplier = 1))
    CharmDomain.FORTUNE_COOKIE -> common(
        effect = hand(per = PerDomain.GROWN, multiplier = 1),
        GrowthDomain(on = GrowthEventDomain.TREAT_USED, by = 1),
    )
    CharmDomain.RETURN_STAMP -> common(
        effect = hand(per = PerDomain.GROWN, multiplier = 3),
        GrowthDomain(on = GrowthEventDomain.PARCEL_LEFT, by = 1),
    )
    CharmDomain.SNAIL -> uncommon(each(CardMatchDomain.ACES_AND_SMALL_ODDS, multiplier = 8))
    CharmDomain.THORN -> uncommon(each(CardMatchDomain.MOSS, points = 50))
    CharmDomain.TEASPOON -> uncommon(each(CardMatchDomain.PIP, multiplier = 7))
    CharmDomain.PRISM -> uncommon(each(CardMatchDomain.WICK, buttons = 1))
    CharmDomain.DOORSTOP -> uncommon(each(CardMatchDomain.BRAM, times = 150, chance = 2))
    CharmDomain.NOODLES -> uncommon(
        effect = hand(per = PerDomain.GROWN, times = 101),
        GrowthDomain(on = GrowthEventDomain.SWAP, by = -5),
        starts = 100,
        crumbles = true,
    )
    CharmDomain.ALBUM -> uncommon(
        effect = hand(per = PerDomain.GROWN, times = 125),
        GrowthDomain(on = GrowthEventDomain.CARD_ADDED, by = 1),
    )
    CharmDomain.TROUSERS -> uncommon(
        effect = hand(per = PerDomain.GROWN, multiplier = 2),
        GrowthDomain(on = GrowthEventDomain.HAND_WITH_TWO_PAIR, by = 1),
    )
    CharmDomain.SAFE -> uncommon(hand(per = PerDomain.BUTTON, points = 2))
    CharmDomain.SODA -> uncommon(
        effect = CharmEffectDomain.CountAgain(CardMatchDomain.ANY),
        GrowthDomain(on = GrowthEventDomain.HAND, by = -1),
        starts = 10,
        crumbles = true,
    )
    CharmDomain.TELESCOPE -> uncommon(CharmEffectDomain.MayPractise(chance = 4))
    CharmDomain.TIARA -> uncommon(CharmEffectDomain.TrimsFaces(TrimDomain.GILDED))
    CharmDomain.RECEIPT -> uncommon(each(CardMatchDomain.GILDED, buttons = 3))
    CharmDomain.ROCKING_HORSE -> uncommon(CharmEffectDomain.HeldAgain(times = 1))
    CharmDomain.TEA_TROLLEY -> uncommon(CharmEffectDomain.BringsTreats(treats = 1))
    CharmDomain.DISCO_BALL -> uncommon(
        effect = hand(per = PerDomain.GROWN, multiplier = 2),
        GrowthDomain(on = GrowthEventDomain.LOOK, by = 1),
    )
    CharmDomain.SCOREBOARD -> rare(hand(per = PerDomain.UNCOMMON_CHARM, times = 150))
    CharmDomain.PERISCOPE -> rare(CharmEffectDomain.CopiesFirst)
    CharmDomain.SCHOOLBAG -> rare(bends(BendDomain.FREE_LESSONS))
}

private fun common(
    effect: CharmEffectDomain,
    vararg growth: GrowthDomain,
    starts: Int = 0,
    crumbles: Boolean = false,
    breaks: Int = 0,
) = CharmRules(
    rarity = RarityDomain.COMMON,
    effect = effect,
    growth = growth.toList(),
    starts = starts,
    crumbles = crumbles,
    breaks = breaks,
)

private fun uncommon(
    effect: CharmEffectDomain,
    vararg growth: GrowthDomain,
    starts: Int = 0,
    crumbles: Boolean = false,
) = CharmRules(
    rarity = RarityDomain.UNCOMMON,
    effect = effect,
    growth = growth.toList(),
    starts = starts,
    crumbles = crumbles,
)

private fun rare(effect: CharmEffectDomain) =
    CharmRules(rarity = RarityDomain.RARE, effect = effect)

private fun odd(effect: CharmEffectDomain) =
    CharmRules(rarity = RarityDomain.ODD, effect = effect)

private fun bends(bend: BendDomain, amount: Int = 1) =
    CharmEffectDomain.Bends(bend = bend, amount = amount)

private fun hand(
    needs: HandNeedDomain = HandNeedDomain.NOTHING,
    per: PerDomain = PerDomain.HAND,
    points: Int = 0,
    multiplier: Int = 0,
    times: Int = 100,
) = CharmEffectDomain.WholeHand(
    gain = GainDomain(points = points, multiplier = multiplier, times = times),
    needs = needs,
    per = per,
)

private fun each(
    cards: CardMatchDomain,
    points: Int = 0,
    multiplier: Int = 0,
    times: Int = 100,
    buttons: Int = 0,
    chance: Int = 1,
) = CharmEffectDomain.EachCounted(
    cards = cards,
    gain = GainDomain(
        points = points,
        multiplier = multiplier,
        times = times,
        buttons = buttons,
    ),
    chance = chance,
)

private fun held(cards: CardMatchDomain, multiplier: Int = 0, times: Int = 100) =
    CharmEffectDomain.EachHeld(
        cards = cards,
        gain = GainDomain(multiplier = multiplier, times = times),
    )
