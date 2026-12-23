package com.eyther.lumbridge.games.nestguard.presentation.components

import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain

/** Everything that can be done while a room is played. */
internal data class BattleActions(
    val onPlayed: (seconds: Float) -> Unit,
    val onLeave: () -> Unit,
    val onGoal: (goal: GoalDomain) -> Unit,
    val onBigMove: (hero: HeroDomain) -> Unit,
    val onLevelUp: (hero: HeroDomain) -> Unit,
    val onHeroMoved: (hero: HeroDomain, spot: SpotDomain) -> Unit,
    val onHelper: (helper: HelperDomain) -> Unit,
    val onHelperLater: (later: Boolean) -> Unit,
    val onSpeed: () -> Unit,
)
