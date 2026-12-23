package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.presentation.theme.Hour

/**
 * What the board writes, already in the player's language.
 *
 * @param inARow has a [COUNT] where the number goes.
 * @param loot what something is called the first time it breaks.
 */
@Immutable
internal data class RunShouts(
    val hours: Map<Hour, String>,
    val districts: Map<DistrictDomain, String>,
    val signs: Map<DistrictDomain, List<String>>,
    val loot: Map<LootDomain, String>,
    val fell: List<String>,
    val bumped: List<String>,
    val pigeon: String,
    val closeShave: String,
    val umbrella: String,
    val inARow: String,
    val best: String,
    val carryOn: String,
) {
    companion object {
        const val COUNT = "#"
    }
}
