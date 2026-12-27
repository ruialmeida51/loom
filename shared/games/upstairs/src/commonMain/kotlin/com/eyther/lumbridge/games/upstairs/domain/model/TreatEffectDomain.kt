package com.eyther.lumbridge.games.upstairs.domain.model

sealed interface TreatEffectDomain {
    // How many picked cards it works on, at most. 0 when it needs none.
    val cards: Int get() = 0

    /** Puts [times] more of the picked card in the deck and in the hand. */
    data class Copies(val times: Int) : TreatEffectDomain {
        override val cards = 1
    }

    data class Removes(override val cards: Int) : TreatEffectDomain

    data class ChangesSuit(val suit: SuitDomain, override val cards: Int) : TreatEffectDomain

    data class RaisesRank(override val cards: Int) : TreatEffectDomain

    /** Turns the second picked card into the first. */
    data object MakesTwins : TreatEffectDomain {
        override val cards = 2
    }

    data class Trims(val trim: TrimDomain, override val cards: Int) : TreatEffectDomain

    data class Seals(val wax: WaxDomain) : TreatEffectDomain {
        override val cards = 1
    }

    /** Gives the picked card any finish. */
    data object FinishesCard : TreatEffectDomain {
        override val cards = 1
    }

    /** Doubles the buttons, by [most] at most. */
    data class DoublesButtons(val most: Int) : TreatEffectDomain

    /** Pays what every charm would sell for, [most] at most. */
    data class PaysForCharms(val most: Int) : TreatEffectDomain

    /**
     * Any charm, when there is a place for it.
     *
     * @param rarity null when it can be anything.
     * @param emptiesPurse it costs every button there is.
     */
    data class FindsCharm(
        val rarity: RarityDomain? = null,
        val emptiesPurse: Boolean = false,
    ) : TreatEffectDomain

    /** @param chance one time out of this many it gives any charm a finish. */
    data class MayFinishCharm(val chance: Int) : TreatEffectDomain

    data class GivesHands(val hands: Int) : TreatEffectDomain

    data class GivesTreats(val treats: Int) : TreatEffectDomain

    data class Practises(val kinds: Int) : TreatEffectDomain

    /** Every kind of hand at once. */
    data object PractisesAll : TreatEffectDomain

    /** Does what the treat before it did, by being one more of it. */
    data object RepeatsLast : TreatEffectDomain

    /** Finishes any charm in rainbow and destroys all the others. */
    data object Possesses : TreatEffectDomain

    /** Makes any charm see-through, for one card less in the hand. */
    data object MakesSeeThrough : TreatEffectDomain

    /** Destroys cards of the hand, whichever they are. */
    data class Burns(val held: Int, val buttons: Int) : TreatEffectDomain

    /** Turns one held card into [faces] trimmed ones. */
    data class DressesUp(val faces: Int) : TreatEffectDomain

    /** The whole hand gets one suit, whichever it is. */
    data object MakesOneSuit : TreatEffectDomain

    /** The whole hand gets one rank, whichever it is, for one card less in the hand. */
    data object MakesOneRank : TreatEffectDomain
}
