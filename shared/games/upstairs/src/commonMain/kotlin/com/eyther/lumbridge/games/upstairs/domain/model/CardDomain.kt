package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * Every card in the house. What each one does is in the tuning.
 *
 * @param aimed is played on one foe.
 * @param once leaves for the rest of the fight after it is played.
 */
enum class CardDomain(
    val suit: SuitDomain,
    val steam: Int,
    val aimed: Boolean = false,
    val once: Boolean = false,
) {
    LID_ON(suit = SuitDomain.TEA, steam = 1),
    POUR(suit = SuitDomain.TEA, steam = 1, aimed = true),
    BOIL_OVER(suit = SuitDomain.TEA, steam = 2),
    WHISTLE(suit = SuitDomain.TEA, steam = 0),
    SECOND_CUP(suit = SuitDomain.TEA, steam = 1),
    SCALD(suit = SuitDomain.TEA, steam = 1, aimed = true),
    KETTLE_SONG(suit = SuitDomain.TEA, steam = 1, once = true),
    POKE(suit = SuitDomain.PRICKLE, steam = 1, aimed = true),
    NEEDLES(suit = SuitDomain.PRICKLE, steam = 1, aimed = true),
    THORNS(suit = SuitDomain.PRICKLE, steam = 1),
    CACTUS_HUG(suit = SuitDomain.PRICKLE, steam = 2, aimed = true),
    REPOT(suit = SuitDomain.PRICKLE, steam = 0),
    GROW(suit = SuitDomain.PRICKLE, steam = 1, once = true),
    BULB(suit = SuitDomain.LIGHT, steam = 0),
    DAZZLE(suit = SuitDomain.LIGHT, steam = 1, aimed = true),
    SPOTLIGHT(suit = SuitDomain.LIGHT, steam = 2),
    TERRIBLE_IDEA(suit = SuitDomain.LIGHT, steam = 1, once = true),
    LONG_STARE(suit = SuitDomain.LIGHT, steam = 1, aimed = true),
    SHADE(suit = SuitDomain.LIGHT, steam = 1),
    SWISH(suit = SuitDomain.SWEEP, steam = 1),
    DUSTPAN(suit = SuitDomain.SWEEP, steam = 1),
    BROOMSTICK(suit = SuitDomain.SWEEP, steam = 2, aimed = true),
    UNDER_THE_RUG(suit = SuitDomain.SWEEP, steam = 1, aimed = true, once = true),
    CLEANING_SPREE(suit = SuitDomain.SWEEP, steam = 1),
    TIDY_HAND(suit = SuitDomain.SWEEP, steam = 0),
    ODD_PAIR(suit = SuitDomain.SWEEP, steam = 1),
    FLUFF(suit = SuitDomain.FLUFF, steam = 1, once = true),
}
