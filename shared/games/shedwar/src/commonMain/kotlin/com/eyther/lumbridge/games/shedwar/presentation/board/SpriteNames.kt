package com.eyther.lumbridge.games.shedwar.presentation.board

import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain

internal val FighterDomain.sprite: String
    get() = "${age.name.lowercase()}_${role.name.lowercase()}"

internal val AgeDomain.shed: String get() = "shed_${name.lowercase()}"

internal val AgeDomain.turret: String get() = "turret_${name.lowercase()}"

internal val AgeDomain.shot: String get() = "shot_${name.lowercase()}"
