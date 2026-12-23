package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.BossDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import org.jetbrains.compose.resources.StringResource

/** @param hero null when one of the three troublemakers is speaking. */
internal data class StoryLine(
    val text: StringResource,
    val hero: HeroDomain? = null,
    val boss: BossDomain? = null,
    val asleep: Boolean = false,
)
