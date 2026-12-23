package com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShelfDomain

/**
 * A war as everything around the board tells it. The board itself reads the battle.
 *
 * @param agePart from 0 to 1, how nearly the next age is there. Null in the last one.
 * @param specialPart from 0 to 1, how nearly the special is ready.
 * @param yourLife what is left of your shed, from 0 to 1.
 */
data class WarGlance(
    val coins: Int,
    val age: AgeDomain,
    val agePart: Float?,
    val offers: List<FighterOffer>,
    val shelf: ShelfDomain,
    val shelfAffordable: Boolean,
    val specialPart: Float,
    val yourLife: Float,
    val hisLife: Float,
    val hisAge: AgeDomain,
    val yours: Int,
    val his: Int,
)
