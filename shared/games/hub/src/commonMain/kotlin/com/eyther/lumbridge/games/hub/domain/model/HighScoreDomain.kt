package com.eyther.lumbridge.games.hub.domain.model

import com.eyther.lumbridge.features.household.domain.model.MemberDomain

/** @param mine it belongs to whoever is signed in. */
data class HighScoreDomain(val member: MemberDomain, val best: Int, val mine: Boolean)
