package com.eyther.lumbridge.games.shedwar.presentation.components

import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain

internal data class WarActions(
    val onPlayed: (seconds: Float) -> Unit,
    val onSent: (role: RoleDomain) -> Unit,
    val onShelfBought: () -> Unit,
    val onUnleashed: () -> Unit,
    val onAgedUp: () -> Unit,
    val onSpeed: () -> Unit,
    val onLeave: () -> Unit,
)
