package com.eyther.lumbridge.games.catrunner.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedMission(val kind: String, val level: Int = 0)
