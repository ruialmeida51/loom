package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.runtime.Immutable

/** One number of how it went, such as 655 metres. */
@Immutable
data class GameFact(val value: String, val label: String)
