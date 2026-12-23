package com.eyther.lumbridge.games.buttonbox.domain.model

import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning

/**
 * One drawer of the sewing box.
 *
 * @param par how many swaps still earn all three spools.
 */
data class BoxDrawerDomain(
    val number: Int,
    val shape: BoxShapeDomain,
    val kinds: List<ButtonKindDomain>,
    val goals: List<BoxGoalDomain>,
    val par: Int,
) {
    // The drawers that share a keepsake share a theme.
    val theme: BoxThemeDomain
        get() = BoxThemeDomain.at((number - 1) / BoxTuning.DRAWERS_PER_KEEPSAKE)
}
