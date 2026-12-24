package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain

/**
 * What the board writes, already in the player's language.
 *
 * @param hints how a place is played, below its name.
 * @param inARow has a [COUNT] where the number goes, as has [escapePays].
 * @param loot what something is called the first time it breaks.
 * @param chases what the fishmonger shouts, one after another, and [escapes] is how it ends.
 */
@Immutable
internal data class RunShouts(
    val districts: Map<DistrictDomain, String>,
    val hints: Map<PlaceDomain, String>,
    val signs: Map<DistrictDomain, List<String>>,
    val loot: Map<LootDomain, String>,
    val powers: Map<PowerDomain, String>,
    val fell: List<String>,
    val bumped: List<String>,
    val chases: List<String>,
    val escapes: List<String>,
    val pigeon: String,
    val closeShave: String,
    val shield: String,
    val chased: String,
    val jumpTheCrates: String,
    val escapePays: String,
    val cleanEscape: String,
    val inARow: String,
    val best: String,
    val carryOn: String,
) {
    companion object {
        const val COUNT = "#"
    }
}
