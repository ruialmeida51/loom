package com.eyther.lumbridge.games.nestguard.presentation.components

import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestEffect
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

/** Everything the page of a round can ask for. */
internal class BattleActions(
    val onPlayed: (seconds: Float) -> List<NestEffect>,
    val onLeave: () -> Unit,
    val onNextWave: () -> Unit,
    val onSpeed: () -> Unit,
    val onPaused: (paused: Boolean) -> Unit,
    val onBoardTapped: (at: BoardSpot) -> Unit,
    val onSpotTapped: (spot: Int) -> Unit,
    val onBuild: (helper: HelperDomain) -> Unit,
    val onLevelUp: () -> Unit,
    val onWay: (way: WayDomain) -> Unit,
    val onSell: () -> Unit,
    val onPowerTapped: (power: PowerDomain) -> Unit,
    val onPowerDropped: (power: PowerDomain, at: BoardSpot) -> Unit,
    val onPowerAtFront: (power: PowerDomain) -> Unit,
    val onNext: () -> Unit,
    val onAgain: () -> Unit,
)
