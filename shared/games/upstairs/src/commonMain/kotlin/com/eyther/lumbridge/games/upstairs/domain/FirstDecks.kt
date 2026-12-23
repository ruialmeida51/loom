package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain

// What each hero starts a climb with. Part of the tuning.
internal val HeroDomain.firstDeck: List<HeldCardDomain>
    get() = when (this) {
        HeroDomain.MOSS -> List(4) { CardDomain.POKE } +
            List(3) { CardDomain.LID_ON } +
            listOf(CardDomain.NEEDLES, CardDomain.THORNS)
        HeroDomain.PIP -> List(3) { CardDomain.POUR } +
            CardDomain.POKE +
            List(4) { CardDomain.LID_ON } +
            listOf(CardDomain.WHISTLE, CardDomain.SCALD)
        HeroDomain.WICK -> List(2) { CardDomain.DAZZLE } +
            List(2) { CardDomain.POKE } +
            List(3) { CardDomain.SHADE } +
            CardDomain.LID_ON +
            List(2) { CardDomain.BULB }
        HeroDomain.BRAM -> List(3) { CardDomain.SWISH } +
            listOf(CardDomain.BROOMSTICK, CardDomain.POKE) +
            List(3) { CardDomain.DUSTPAN } +
            listOf(CardDomain.LID_ON, CardDomain.CLEANING_SPREE)
    }.map(::HeldCardDomain)
