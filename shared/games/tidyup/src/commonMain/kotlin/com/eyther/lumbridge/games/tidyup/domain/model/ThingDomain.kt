package com.eyther.lumbridge.games.tidyup.domain.model

/** What can stand on a shelf. Each kind can only be tidied by its own idea. */
enum class ThingDomain(val idea: IdeaDomain) {
    BOOK(IdeaDomain.COLOUR),
    CARTRIDGE(IdeaDomain.COLOUR),
    CRAYON(IdeaDomain.COLOUR),
    TALL_BOOK(IdeaDomain.HEIGHT),
    ROCKET(IdeaDomain.HEIGHT),
    BOTTLE(IdeaDomain.FULLNESS),
    POTION(IdeaDomain.FULLNESS),
    CAT(IdeaDomain.SIZE),
    GHOST(IdeaDomain.SIZE),
    ROBOT(IdeaDomain.SIZE),
    BEAR(IdeaDomain.SIZE),
    MUG(IdeaDomain.FACING),
    DUCK(IdeaDomain.FACING),
    DINOSAUR(IdeaDomain.FACING),
    PICTURE(IdeaDomain.STRAIGHT),
    POSTER(IdeaDomain.STRAIGHT),
    CANDLE(IdeaDomain.BURNT),
}
