package com.eyther.lumbridge.games.nestguard.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedHelper(
    val spot: Int = 0,
    val helper: String = "",
    val level: Int = 1,
    val way: String? = null,
    val paid: Int = 0,
)
