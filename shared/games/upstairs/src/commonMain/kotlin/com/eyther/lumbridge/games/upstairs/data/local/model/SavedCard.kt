package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedCard(val card: String, val sharp: Boolean = false)
