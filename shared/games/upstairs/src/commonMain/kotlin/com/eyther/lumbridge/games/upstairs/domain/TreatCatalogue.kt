package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain

// What every treat does, with its numbers.
val TreatDomain.effect: TreatEffectDomain
    get() = when (this) {
        TreatDomain.CARBON_PAPER -> TreatEffectDomain.Copies(times = 1)
        TreatDomain.PEDAL_BIN -> TreatEffectDomain.Removes(cards = 2)
        TreatDomain.CACTUS_JUICE -> becomes(SuitDomain.MOSS)
        TreatDomain.COLD_TEA -> becomes(SuitDomain.PIP)
        TreatDomain.LAMP_OIL -> becomes(SuitDomain.WICK)
        TreatDomain.FLOOR_WAX -> becomes(SuitDomain.BRAM)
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
        TreatDomain.MYSTERY_PARCEL -> TreatEffectDomain.FindsCharm()
        TreatDomain.SECOND_WIND -> TreatEffectDomain.GivesHands(hands = 1)
        TreatDomain.ECHO -> TreatEffectDomain.RepeatsLast
        TreatDomain.PAWN_TICKET -> TreatEffectDomain.PaysForCharms(most = 50)
        TreatDomain.GLITTER_POT -> TreatEffectDomain.MayFinishCharm(chance = 4)
        TreatDomain.HAMPER -> TreatEffectDomain.GivesTreats(treats = 2)
        TreatDomain.EVENING_CLASS -> TreatEffectDomain.Practises(kinds = 2)
        TreatDomain.SEANCE -> TreatEffectDomain.Copies(times = 2)
        TreatDomain.GOLD_WAX -> TreatEffectDomain.Seals(WaxDomain.GOLD)
        TreatDomain.RED_WAX -> TreatEffectDomain.Seals(WaxDomain.RED)
        TreatDomain.BLUE_WAX -> TreatEffectDomain.Seals(WaxDomain.BLUE)
        TreatDomain.PURPLE_WAX -> TreatEffectDomain.Seals(WaxDomain.PURPLE)
        TreatDomain.GOOD_VARNISH -> TreatEffectDomain.FinishesCard
        TreatDomain.POSSESSION -> TreatEffectDomain.Possesses
        TreatDomain.FADING_PHOTO -> TreatEffectDomain.MakesSeeThrough
        TreatDomain.BONFIRE -> TreatEffectDomain.Burns(held = 5, buttons = 20)
        TreatDomain.MASQUERADE -> TreatEffectDomain.DressesUp(faces = 3)
        TreatDomain.FAMILY_REUNION -> TreatEffectDomain.MakesOneSuit
        TreatDomain.MATCHING_COATS -> TreatEffectDomain.MakesOneRank
        TreatDomain.LAST_WILL -> TreatEffectDomain.FindsCharm(
            rarity = RarityDomain.RARE,
            emptiesPurse = true,
        )
        TreatDomain.PENTHOUSE_KEY -> TreatEffectDomain.FindsCharm(rarity = RarityDomain.ODD)
        TreatDomain.LONG_NIGHT -> TreatEffectDomain.PractisesAll
    }

private fun becomes(suit: SuitDomain) = TreatEffectDomain.ChangesSuit(suit = suit, cards = 3)

private fun trims(trim: TrimDomain, cards: Int) =
    TreatEffectDomain.Trims(trim = trim, cards = cards)
