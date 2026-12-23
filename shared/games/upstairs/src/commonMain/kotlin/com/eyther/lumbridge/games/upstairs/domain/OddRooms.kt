package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.OddOutcomeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OddRoomDomain

// The two things to choose from in each odd room. Part of the tuning.
internal val OddRoomDomain.choices: List<List<OddOutcomeDomain>>
    get() = when (this) {
        OddRoomDomain.SLEEPER -> listOf(
            listOf(OddOutcomeDomain.Life(amount = -12), OddOutcomeDomain.Keepsake),
            listOf(OddOutcomeDomain.Life(amount = 15)),
        )
        OddRoomDomain.PORTRAIT -> listOf(
            listOf(OddOutcomeDomain.LoseCard),
            listOf(OddOutcomeDomain.Fluff(cards = 1), OddOutcomeDomain.Buttons(amount = 60)),
        )
        OddRoomDomain.BATH -> listOf(
            listOf(OddOutcomeDomain.Life(amount = 999), OddOutcomeDomain.Fluff(cards = 2)),
            listOf(OddOutcomeDomain.MostLife(amount = 10)),
        )
        OddRoomDomain.STAIRS_DOWN -> listOf(
            listOf(OddOutcomeDomain.SharpenAny(cards = 2)),
            listOf(OddOutcomeDomain.Life(amount = -8), OddOutcomeDomain.Buttons(amount = 80)),
        )
        OddRoomDomain.TELEPHONE -> listOf(
            listOf(OddOutcomeDomain.Life(amount = -6), OddOutcomeDomain.StrongCard),
            emptyList(),
        )
    }
