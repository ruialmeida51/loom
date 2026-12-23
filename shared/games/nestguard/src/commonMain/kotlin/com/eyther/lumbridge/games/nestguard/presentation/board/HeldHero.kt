package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain

/** A hero under a finger. [moved] once it has gone far enough not to be a tap. */
internal data class HeldHero(
    val hero: HeroDomain,
    val from: Offset,
    val at: Offset,
    val moved: Boolean = false,
)
