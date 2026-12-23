package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain

/** A card on its way out of the hand. [part] goes from 0 to 1. */
internal data class FlyingCard(val card: HeldCardDomain, val part: Float = 0f)
