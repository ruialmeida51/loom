package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

/** @param charms from before a charm could have a finish. [offers] has taken their place. */
@Serializable
internal data class SavedShop(
    val charms: List<String> = emptyList(),
    val offers: List<SavedOffer> = emptyList(),
    val treats: List<String>,
    val lessons: List<String>,
    val parcels: List<SavedParcel> = emptyList(),
    val looks: Int,
    val freeLooks: Int = 0,
    val isFree: Boolean = false,
)
