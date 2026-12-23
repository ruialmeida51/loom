package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import org.jetbrains.compose.resources.StringResource

internal val UnlockDomain.nameText: StringResource
    get() = keepsake?.nameText ?: hero?.nameText ?: goalText
