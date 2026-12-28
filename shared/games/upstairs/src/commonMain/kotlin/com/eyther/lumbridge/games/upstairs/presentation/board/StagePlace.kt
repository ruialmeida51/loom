package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain

/** What a stair is played with, for whoever has to know where on the screen it is. */
internal sealed interface StagePlace {
    data class Card(val id: Int) : StagePlace

    /** Where a played card belongs, wherever it is on its way there. */
    data class Table(val id: Int) : StagePlace

    data class Charm(val charm: CharmDomain) : StagePlace

    data object Values : StagePlace

    data object Guard : StagePlace
}
