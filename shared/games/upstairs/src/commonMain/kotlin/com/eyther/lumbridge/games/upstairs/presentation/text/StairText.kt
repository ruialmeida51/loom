package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import org.jetbrains.compose.resources.StringResource

// Whoever guards it.
internal val StairDomain.nameText: StringResource
    get() = rule?.words?.name ?: guard.nameText
