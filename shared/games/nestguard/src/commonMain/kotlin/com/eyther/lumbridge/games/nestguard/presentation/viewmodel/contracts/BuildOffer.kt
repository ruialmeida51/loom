package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain

data class BuildOffer(val helper: HelperDomain, val price: Int, val affordable: Boolean)
