package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.runtime.compositionLocalOf

// Something lies over the whole game, such as the volumes, so no board moves on.
val LocalBoardHeld = compositionLocalOf { false }
