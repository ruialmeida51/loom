package com.eyther.lumbridge.games.upstairs.domain.model

/** One thing a card does. Hits are multiplied, nothing else is. */
sealed interface CardEffectDomain {
    val strength: StrengthDomain

    /** Changes the player rather than a foe. */
    sealed interface OnYou : CardEffectDomain

    data class Hit(
        override val strength: StrengthDomain,
        val times: StrengthDomain = StrengthDomain(plain = 1),
    ) : CardEffectDomain

    data class HitEveryone(override val strength: StrengthDomain) : CardEffectDomain

    data class HitAtRandom(
        override val strength: StrengthDomain,
        val times: StrengthDomain,
    ) : CardEffectDomain

    /** Hits for all the block there is, [strength] times. */
    data class HitWithBlock(override val strength: StrengthDomain) : CardEffectDomain

    /** Hits for every card played this turn, and [strength] on top. */
    data class HitPerCard(override val strength: StrengthDomain) : CardEffectDomain

    data class Block(override val strength: StrengthDomain) : OnYou

    data class Burn(override val strength: StrengthDomain) : CardEffectDomain

    data class BurnEveryone(override val strength: StrengthDomain) : CardEffectDomain

    data class MultiplyBurn(override val strength: StrengthDomain) : CardEffectDomain

    data class WeakenEveryone(override val strength: StrengthDomain) : CardEffectDomain

    data class Expose(override val strength: StrengthDomain) : CardEffectDomain

    data class Draw(override val strength: StrengthDomain) : OnYou

    data class Steam(override val strength: StrengthDomain) : OnYou

    data class Thorns(override val strength: StrengthDomain) : OnYou

    data class HitHarder(override val strength: StrengthDomain) : OnYou

    /** Every turn starts at this multiplier. */
    data class StartAt(override val strength: StrengthDomain) : OnYou

    data class RaiseMultiplier(override val strength: StrengthDomain) : OnYou

    data class TimesMultiplier(override val strength: StrengthDomain) : OnYou

    /** The next cards happen twice. */
    data class Repeat(override val strength: StrengthDomain) : OnYou

    data class LoseLife(override val strength: StrengthDomain) : OnYou

    data class BinFluff(override val strength: StrengthDomain) : OnYou

    /** Removes a foe with less life than [strength]. */
    data class SweepAway(override val strength: StrengthDomain) : CardEffectDomain

    /** Swaps the hand for as many cards, and [strength] more. */
    data class SwapHand(override val strength: StrengthDomain) : OnYou
}
