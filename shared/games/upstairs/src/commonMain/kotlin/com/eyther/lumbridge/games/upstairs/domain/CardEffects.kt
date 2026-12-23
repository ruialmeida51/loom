package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StrengthDomain

// What each card does, plain and sharpened. Part of the tuning.
val CardDomain.effects: List<CardEffectDomain>
    get() = Effects.getValue(this)

private val Effects: Map<CardDomain, List<CardEffectDomain>> = mapOf(
    CardDomain.LID_ON to listOf(CardEffectDomain.Block(6 orSharp 9)),
    CardDomain.POUR to listOf(
        CardEffectDomain.Hit(5 orSharp 8),
        CardEffectDomain.Burn(2 orSharp 2),
    ),
    CardDomain.BOIL_OVER to listOf(
        CardEffectDomain.HitEveryone(8 orSharp 11),
        CardEffectDomain.BurnEveryone(3 orSharp 3),
    ),
    CardDomain.WHISTLE to listOf(CardEffectDomain.WeakenEveryone(1 orSharp 2)),
    CardDomain.SECOND_CUP to listOf(
        CardEffectDomain.Draw(2 orSharp 3),
        CardEffectDomain.Block(3 orSharp 3),
    ),
    CardDomain.SCALD to listOf(CardEffectDomain.MultiplyBurn(2 orSharp 3)),
    CardDomain.KETTLE_SONG to listOf(CardEffectDomain.StartAt(2 orSharp 3)),
    CardDomain.POKE to listOf(CardEffectDomain.Hit(7 orSharp 10)),
    CardDomain.NEEDLES to listOf(CardEffectDomain.Hit(strength = 2 orSharp 2, times = 4 orSharp 5)),
    CardDomain.THORNS to listOf(
        CardEffectDomain.Block(4 orSharp 4),
        CardEffectDomain.Thorns(3 orSharp 5),
    ),
    CardDomain.CACTUS_HUG to listOf(CardEffectDomain.HitWithBlock(1 orSharp 2)),
    CardDomain.REPOT to listOf(
        CardEffectDomain.LoseLife(3 orSharp 3),
        CardEffectDomain.Steam(2 orSharp 3),
    ),
    CardDomain.GROW to listOf(CardEffectDomain.HitHarder(2 orSharp 3)),
    CardDomain.BULB to listOf(CardEffectDomain.RaiseMultiplier(1 orSharp 2)),
    CardDomain.DAZZLE to listOf(
        CardEffectDomain.Hit(4 orSharp 7),
        CardEffectDomain.Expose(2 orSharp 2),
    ),
    CardDomain.SPOTLIGHT to listOf(CardEffectDomain.TimesMultiplier(2 orSharp 3)),
    CardDomain.TERRIBLE_IDEA to listOf(CardEffectDomain.Draw(4 orSharp 5)),
    CardDomain.LONG_STARE to listOf(CardEffectDomain.HitPerCard(0 orSharp 5)),
    CardDomain.SHADE to listOf(
        CardEffectDomain.Block(4 orSharp 7),
        CardEffectDomain.Draw(1 orSharp 1),
    ),
    CardDomain.SWISH to listOf(CardEffectDomain.HitEveryone(4 orSharp 7)),
    CardDomain.DUSTPAN to listOf(
        CardEffectDomain.Block(5 orSharp 8),
        CardEffectDomain.BinFluff(1 orSharp 1),
    ),
    CardDomain.BROOMSTICK to listOf(CardEffectDomain.Hit(16 orSharp 22)),
    CardDomain.UNDER_THE_RUG to listOf(CardEffectDomain.SweepAway(25 orSharp 40)),
    CardDomain.CLEANING_SPREE to listOf(
        CardEffectDomain.HitAtRandom(strength = 4 orSharp 5, times = 3 orSharp 3),
    ),
    CardDomain.TIDY_HAND to listOf(CardEffectDomain.SwapHand(0 orSharp 1)),
    CardDomain.ODD_PAIR to listOf(CardEffectDomain.Repeat(1 orSharp 2)),
    CardDomain.FLUFF to emptyList(),
)

private infix fun Int.orSharp(sharp: Int) = StrengthDomain(plain = this, sharp = sharp)
