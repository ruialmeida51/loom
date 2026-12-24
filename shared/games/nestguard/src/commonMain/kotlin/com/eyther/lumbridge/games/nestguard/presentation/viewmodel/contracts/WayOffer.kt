package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

data class WayOffer(val way: WayDomain, val price: Int, val affordable: Boolean)
