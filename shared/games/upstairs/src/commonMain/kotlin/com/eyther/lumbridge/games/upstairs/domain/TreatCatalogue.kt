package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain

// What every treat does, with its numbers.
val TreatDomain.effect: TreatEffectDomain
    get() = when (this) {
        TreatDomain.CARBON_PAPER -> TreatEffectDomain.Copies
        TreatDomain.PEDAL_BIN -> TreatEffectDomain.Removes(cards = 2)
        TreatDomain.CACTUS_JUICE -> becomes(HeroDomain.MOSS)
        TreatDomain.COLD_TEA -> becomes(HeroDomain.PIP)
        TreatDomain.LAMP_OIL -> becomes(HeroDomain.WICK)
        TreatDomain.FLOOR_WAX -> becomes(HeroDomain.BRAM)
        TreatDomain.YEAST -> TreatEffectDomain.RaisesRank(cards = 2)
        TreatDomain.HAND_MIRROR -> TreatEffectDomain.MakesTwins
        TreatDomain.STARCH -> trims(trim = TrimDomain.STARCHED, cards = 2)
        TreatDomain.HOT_SAUCE -> trims(trim = TrimDomain.SPICED, cards = 2)
        TreatDomain.NEEDLE_AND_THREAD -> trims(trim = TrimDomain.PATCHWORK, cards = 1)
        TreatDomain.PORCELAIN_GLAZE -> trims(trim = TrimDomain.PORCELAIN, cards = 1)
        TreatDomain.OUIJA_BOARD -> trims(trim = TrimDomain.HAUNTED, cards = 1)
        TreatDomain.GOLD_LEAF -> trims(trim = TrimDomain.GILDED, cards = 1)
        TreatDomain.WOOLLY_JUMPER -> trims(trim = TrimDomain.COSY, cards = 1)
        TreatDomain.PIGGY_BANK -> TreatEffectDomain.DoublesButtons(most = 20)
        TreatDomain.MYSTERY_PARCEL -> TreatEffectDomain.FindsCharm
        TreatDomain.SECOND_WIND -> TreatEffectDomain.GivesHands(hands = 1)
    }

private fun becomes(suit: HeroDomain) = TreatEffectDomain.ChangesSuit(suit = suit, cards = 3)

private fun trims(trim: TrimDomain, cards: Int) =
    TreatEffectDomain.Trims(trim = trim, cards = cards)
