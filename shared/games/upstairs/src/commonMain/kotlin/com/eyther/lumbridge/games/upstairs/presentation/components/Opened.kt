package com.eyther.lumbridge.games.upstairs.presentation.components

import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain

/** What was held or tapped to hear more about it. */
internal sealed interface Opened {
    data class Card(val card: CardDomain) : Opened

    data class Charm(val charm: CharmDomain) : Opened

    data class Treat(val treat: TreatDomain) : Opened

    data class CharmForSale(val offer: CharmOfferDomain) : Opened

    data class TreatForSale(val treat: TreatDomain) : Opened

    data class Lesson(val kind: HandKindDomain) : Opened

    data class Parcel(val parcel: ParcelDomain) : Opened

    data class Alteration(val alteration: AlterationDomain) : Opened

    data class Item(val item: ParcelItemDomain) : Opened

    data object Hands : Opened
}
