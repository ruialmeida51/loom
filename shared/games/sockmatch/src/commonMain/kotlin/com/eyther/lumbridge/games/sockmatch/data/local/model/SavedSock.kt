package com.eyther.lumbridge.games.sockmatch.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedSock(
    val id: Int,
    val kind: String,
    val gold: Boolean = false,
    val x: Float,
    val y: Float,
    val layer: Int,
    val turn: Float = 0f,
    val insideOut: Boolean = false,
    val tiedTo: Int? = null,
    val ice: Int = 0,
    val shy: Boolean = false,
    val rare: String? = null,
)
