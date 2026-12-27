package com.eyther.lumbridge.games.upstairs.domain.model

/** What made a hand worth more, or less. */
sealed interface CountSourceDomain {
    data object Hand : CountSourceDomain

    data class Card(val id: Int) : CountSourceDomain

    /** @param card the one it happened on, or null when it was the whole hand. */
    data class Charm(val charm: CharmDomain, val card: Int? = null) : CountSourceDomain

    /** Points and multiplier are split evenly. */
    data object Fairness : CountSourceDomain

    data class Rule(val rule: RuleDomain) : CountSourceDomain
}
