package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain

data class FoeGlance(val foe: FoeDomain, val life: Int, val plan: FoeMoveDomain)
