package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedPay(val stair: Int, val hands: Int, val interest: Int, val charms: Int)
