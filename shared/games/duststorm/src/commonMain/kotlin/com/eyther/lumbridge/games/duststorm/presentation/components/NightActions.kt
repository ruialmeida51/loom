package com.eyther.lumbridge.games.duststorm.presentation.components

import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay

/** Everything a night can be told, so the pages over it need not pass each one along. */
internal class NightActions(
    val onPlayed: (seconds: Float, way: StormWay?) -> Unit,
    val onPaused: (paused: Boolean) -> Unit,
    val onWalksAlone: (walksAlone: Boolean) -> Unit,
    val onIdea: (idea: StormIdeaDomain) -> Unit,
    val onPick: (pick: StormPickDomain) -> Unit,
    val onSwap: () -> Unit,
    val onRefuse: (pick: StormPickDomain) -> Unit,
    val onSkip: () -> Unit,
    val onChestClosed: () -> Unit,
    val onNoDawn: () -> Unit,
    val onBed: () -> Unit,
    val onAgain: () -> Unit,
    val onShop: () -> Unit,
    val onLeave: () -> Unit,
)
