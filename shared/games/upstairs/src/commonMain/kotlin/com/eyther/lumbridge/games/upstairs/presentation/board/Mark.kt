package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.graphics.Color

/** Something that stays on a foe or on the player, with how much of it is left. */
internal data class Mark(val word: FightWord, val number: Int, val colour: Color)
