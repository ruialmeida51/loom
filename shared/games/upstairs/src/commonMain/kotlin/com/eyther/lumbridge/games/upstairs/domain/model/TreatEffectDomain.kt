package com.eyther.lumbridge.games.upstairs.domain.model

sealed interface TreatEffectDomain {
    // How many picked cards it works on, at most. 0 when it needs none.
    val cards: Int

    /** Puts another of the picked card in the deck and in the hand. */
    data object Copies : TreatEffectDomain {
        override val cards = 1
    }

    data class Removes(override val cards: Int) : TreatEffectDomain

    data class ChangesSuit(val suit: HeroDomain, override val cards: Int) : TreatEffectDomain

    data class RaisesRank(override val cards: Int) : TreatEffectDomain

    /** Turns the second picked card into the first. */
    data object MakesTwins : TreatEffectDomain {
        override val cards = 2
    }

    data class Trims(val trim: TrimDomain, override val cards: Int) : TreatEffectDomain

    /** Doubles the buttons, by [most] at most. */
    data class DoublesButtons(val most: Int) : TreatEffectDomain {
        override val cards = 0
    }

    /** Any charm, when there is a place for it. */
    data object FindsCharm : TreatEffectDomain {
        override val cards = 0
    }

    data class GivesHands(val hands: Int) : TreatEffectDomain {
        override val cards = 0
    }
}
