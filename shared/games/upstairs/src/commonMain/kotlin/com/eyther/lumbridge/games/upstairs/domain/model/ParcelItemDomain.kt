package com.eyther.lumbridge.games.upstairs.domain.model

/** One thing in a parcel. */
sealed interface ParcelItemDomain {
    /** @param card its id means nothing until it is in the deck. */
    data class Card(val card: CardDomain) : ParcelItemDomain

    /** Used at once, on the cards that were dealt. */
    data class Treat(val treat: TreatDomain) : ParcelItemDomain

    data class Lesson(val kind: HandKindDomain) : ParcelItemDomain

    data class Charm(val offer: CharmOfferDomain) : ParcelItemDomain
}
