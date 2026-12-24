package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import org.jetbrains.compose.resources.StringResource

/** @param helper null when [boss] is speaking. */
internal data class StoryLine(
    val text: StringResource,
    val helper: HelperDomain? = null,
    val boss: DustDomain? = null,
    val asleep: Boolean = false,
)
