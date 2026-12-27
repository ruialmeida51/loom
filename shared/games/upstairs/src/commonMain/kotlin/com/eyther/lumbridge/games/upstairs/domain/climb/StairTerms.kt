package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain

/**
 * What changes the stairs ahead, next to the seed.
 *
 * @param hasRules whether the big ones have any.
 * @param rulesPassed how many rules the big stair of this floor has had before.
 * @param floorsDug how many floors lower the house starts by now.
 * @param isFair whether they ask for more, because points and multiplier are split evenly.
 */
data class StairTerms(
    val hasRules: Boolean = true,
    val rulesPassed: Int = 0,
    val floorsDug: Int = 0,
    val trouble: TroubleDomain = TroubleDomain.NONE,
    val isFair: Boolean = false,
)
