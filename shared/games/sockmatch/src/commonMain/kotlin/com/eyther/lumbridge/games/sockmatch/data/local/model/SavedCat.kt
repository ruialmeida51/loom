package com.eyther.lumbridge.games.sockmatch.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedCat(val x: Float, val y: Float, val foldsLeft: Int)
