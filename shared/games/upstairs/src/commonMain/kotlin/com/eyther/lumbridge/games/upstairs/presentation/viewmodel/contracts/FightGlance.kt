package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain

/**
 * A fight as the page around the board tells it: what can be played, and what a screen reader
 * says. The board itself reads the fight on every frame.
 *
 * @param playable where in [cards] the ones there is steam for are.
 * @param foes what each one standing will do, and how much life it has left.
 */
data class FightGlance(
    val life: Int,
    val block: Int,
    val steam: Int,
    val multiplier: Int,
    val cards: List<HeldCardDomain>,
    val playable: List<Int>,
    val foes: List<FoeGlance>,
)
