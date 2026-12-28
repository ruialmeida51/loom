package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LessonDomain

/**
 * What the board writes, already in the player's language.
 *
 * @param lessons what the signs in the first level say.
 * @param loot what there is to steal.
 * @param chases what the fishmonger shouts when she starts throwing.
 */
@Immutable
internal data class RunShouts(
    val lessons: Map<LessonDomain, String>,
    val loot: Map<LootDomain, String>,
    val chases: List<String>,
    val level: String,
    val secret: String,
    val start: String,
    val carryOn: String,
)
