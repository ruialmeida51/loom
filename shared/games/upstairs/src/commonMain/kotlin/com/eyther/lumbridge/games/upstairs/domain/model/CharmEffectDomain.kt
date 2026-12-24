package com.eyther.lumbridge.games.upstairs.domain.model

sealed interface CharmEffectDomain {
    /** @param chance one time out of this many. */
    data class EachCounted(
        val cards: CardMatchDomain,
        val gain: GainDomain,
        val chance: Int = 1,
    ) : CharmEffectDomain

    /** For the cards that stay in the hand. */
    data class EachHeld(val cards: CardMatchDomain, val gain: GainDomain) : CharmEffectDomain

    /** Adds the lowest held card to the multiplier, [times] over. */
    data class LowestHeld(val times: Int) : CharmEffectDomain

    data class WholeHand(
        val gain: GainDomain,
        val needs: HandNeedDomain = HandNeedDomain.NOTHING,
        val per: PerDomain = PerDomain.HAND,
    ) : CharmEffectDomain

    /** Any multiplier from 0 to [most]. */
    data class AnyMultiplier(val most: Int) : CharmEffectDomain

    data class CountAgain(
        val cards: CardMatchDomain,
        val times: Int = 1,
        val needs: HandNeedDomain = HandNeedDomain.NOTHING,
    ) : CharmEffectDomain

    /** Every counted card keeps [points] for good. */
    data class Teaches(val points: Int) : CharmEffectDomain

    data class AfterStair(
        val buttons: Int,
        val per: PerDomain = PerDomain.HAND,
    ) : CharmEffectDomain

    /** It sells for [each] more every time it grows. */
    data class WorthMore(val each: Int) : CharmEffectDomain

    data class Bends(val bend: BendDomain, val amount: Int = 1) : CharmEffectDomain

    /** Does whatever the charm after it does. */
    data object CopiesNext : CharmEffectDomain
}
