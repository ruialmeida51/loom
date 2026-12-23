package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot

internal fun BoardSpot.toOffset(): Offset = Offset(x = x, y = y)
