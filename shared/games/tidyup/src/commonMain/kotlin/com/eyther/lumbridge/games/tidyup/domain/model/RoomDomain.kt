package com.eyther.lumbridge.games.tidyup.domain.model

/** Where the cupboard stands, and what may be in it. They come round in this order. */
enum class RoomDomain(val things: List<ThingDomain>) {
    KITCHEN(
        listOf(ThingDomain.BOTTLE, ThingDomain.MUG, ThingDomain.CAT, ThingDomain.TALL_BOOK),
    ),
    TOY_SHOP(
        listOf(
            ThingDomain.BEAR,
            ThingDomain.DUCK,
            ThingDomain.CRAYON,
            ThingDomain.ROCKET,
            ThingDomain.DINOSAUR,
        ),
    ),
    ODILE(
        listOf(
            ThingDomain.BOTTLE,
            ThingDomain.CAT,
            ThingDomain.CANDLE,
            ThingDomain.PICTURE,
            ThingDomain.BOOK,
        ),
    ),
    WITCH(
        listOf(ThingDomain.POTION, ThingDomain.GHOST, ThingDomain.CANDLE, ThingDomain.PICTURE),
    ),
    ARCADE(
        listOf(
            ThingDomain.CARTRIDGE,
            ThingDomain.ROBOT,
            ThingDomain.ROCKET,
            ThingDomain.POSTER,
        ),
    ),
    STUDY(
        listOf(
            ThingDomain.BOOK,
            ThingDomain.TALL_BOOK,
            ThingDomain.PICTURE,
            ThingDomain.CANDLE,
        ),
    ),
    SPARE_ROOM(
        listOf(
            ThingDomain.CRAYON,
            ThingDomain.MUG,
            ThingDomain.BEAR,
            ThingDomain.TALL_BOOK,
            ThingDomain.POSTER,
        ),
    ),
}
