package com.eyther.lumbridge.games.upstairs.domain.model

/** @param grown how far one that grows, or shrinks, has come. */
data class OwnedCharmDomain(val charm: CharmDomain, val grown: Int = 0)
