package com.eyther.lumbridge.games.duststorm.data.local.model

import kotlinx.serialization.Serializable

@Serializable
data class SavedArm(val weapon: String, val level: Int, val evolved: Boolean = false)
