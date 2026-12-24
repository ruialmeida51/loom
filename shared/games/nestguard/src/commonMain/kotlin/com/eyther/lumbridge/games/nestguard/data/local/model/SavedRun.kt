package com.eyther.lumbridge.games.nestguard.data.local.model

import kotlinx.serialization.Serializable

/** @param level null on the stairs. */
@Serializable
internal data class SavedRun(
    val level: String? = null,
    val wavesCome: Int = 0,
    val lives: Int = 0,
    val buttons: Int = 0,
    val built: List<SavedHelper> = emptyList(),
)
