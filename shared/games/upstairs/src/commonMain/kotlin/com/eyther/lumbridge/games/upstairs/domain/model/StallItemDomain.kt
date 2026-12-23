package com.eyther.lumbridge.games.upstairs.domain.model

/** One thing on the swap table. */
data class StallItemDomain(val ware: WareDomain, val price: Int, val sold: Boolean = false)
