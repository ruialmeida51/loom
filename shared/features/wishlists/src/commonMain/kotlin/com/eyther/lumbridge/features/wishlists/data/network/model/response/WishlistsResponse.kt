package com.eyther.lumbridge.features.wishlists.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WishlistsResponse(
    @SerialName("profiles") val profiles: List<WishlistProfileResponse>,
    @SerialName("wishes") val wishes: List<WishResponse>,
    @SerialName("ideas") val ideas: List<GiftIdeaResponse>,
)
