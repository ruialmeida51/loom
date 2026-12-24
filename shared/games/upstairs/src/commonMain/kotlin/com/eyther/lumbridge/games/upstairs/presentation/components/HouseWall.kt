package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.eyther.lumbridge.games.upstairs.presentation.board.WallBottom
import com.eyther.lumbridge.games.upstairs.presentation.board.WallMiddle
import com.eyther.lumbridge.games.upstairs.presentation.board.WallTop

/** The wall behind everything: cold at the top, warm at the bottom. */
internal fun Modifier.houseWall(): Modifier =
    background(Brush.verticalGradient(listOf(WallTop, WallMiddle, WallBottom)))
