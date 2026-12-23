package com.eyther.lumbridge.features.wishlists.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GiftIdeaResponse(
    @SerialName("id") val id: String,
    @SerialName("author_id") val authorId: String,
    @SerialName("for_user_id") val forUserId: String,
    @SerialName("title") val title: String,
    @SerialName("detail") val detail: String,
    @SerialName("shared") val shared: Boolean,
    @SerialName("given_on") val givenOn: String? = null,
    @SerialName("version") val version: Long,
)
