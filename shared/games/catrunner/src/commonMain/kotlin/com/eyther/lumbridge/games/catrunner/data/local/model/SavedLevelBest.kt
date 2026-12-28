package com.eyther.lumbridge.games.catrunner.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedLevelBest(val fish: Int = 0, val secrets: Int = 0)
