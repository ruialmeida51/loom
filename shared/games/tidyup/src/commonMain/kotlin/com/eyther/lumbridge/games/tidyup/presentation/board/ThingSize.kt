package com.eyther.lumbridge.games.tidyup.presentation.board

import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.ThingDomain

// How wide and tall each thing stands on its shelf.
internal val StoodThingDomain.width: Float
    get() = when (kind) {
        ThingDomain.BOOK -> 27f
        ThingDomain.CARTRIDGE -> 31f
        ThingDomain.CRAYON -> 25f
        ThingDomain.TALL_BOOK -> 25f + shade % 3 * 3
        ThingDomain.ROCKET -> 34f
        ThingDomain.BOTTLE -> 40f
        ThingDomain.POTION -> 46f
        ThingDomain.CAT, ThingDomain.GHOST, ThingDomain.ROBOT, ThingDomain.BEAR ->
            32f + way * 24
        ThingDomain.MUG -> 50f
        ThingDomain.DUCK, ThingDomain.DINOSAUR -> 54f
        ThingDomain.PICTURE, ThingDomain.POSTER -> 58f
        ThingDomain.CANDLE -> 26f
    }

internal val StoodThingDomain.height: Float
    get() = when (kind) {
        ThingDomain.BOOK -> 84f + look * 3
        ThingDomain.CARTRIDGE -> 62f
        ThingDomain.CRAYON -> 80f
        ThingDomain.TALL_BOOK -> 48f + way * 66
        ThingDomain.ROCKET -> 54f + way * 60
        ThingDomain.BOTTLE, ThingDomain.POTION -> 80f
        ThingDomain.CAT, ThingDomain.GHOST, ThingDomain.ROBOT, ThingDomain.BEAR ->
            34f + way * 62
        ThingDomain.MUG, ThingDomain.DUCK -> 50f
        ThingDomain.DINOSAUR -> 54f
        ThingDomain.PICTURE, ThingDomain.POSTER -> 70f
        ThingDomain.CANDLE -> 52f + (1 - way) * 58
    }

// From 0 for the first of its shelf to 1 for the last.
internal val StoodThingDomain.way: Float
    get() = rank / (of - 1).coerceAtLeast(1).toFloat()
