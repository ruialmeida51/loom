package com.eyther.lumbridge.games.buttonbox.domain.model

import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning

/**
 * One drawer of the sewing box.
 *
 * @param map how it is laid out, before any button is in it.
 * @param par how many swaps still earn all three spools.
 * @param limit how many swaps there are, null for as many as it takes.
 */
data class BoxDrawerDomain(
    val number: Int,
    val map: BoxMapDomain,
    val kinds: List<ButtonKindDomain>,
    val goals: List<BoxGoalDomain>,
    val par: Int,
    val limit: Int?,
) {
    val shape: BoxShapeDomain get() = map.shape

    // The drawers that share a keepsake share a theme.
    val theme: BoxThemeDomain
        get() = BoxThemeDomain.at((number - 1) / BoxTuning.DRAWERS_PER_KEEPSAKE)
}
