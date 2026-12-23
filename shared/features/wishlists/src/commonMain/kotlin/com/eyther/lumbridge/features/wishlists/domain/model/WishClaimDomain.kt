package com.eyther.lumbridge.features.wishlists.domain.model

/**
 * Somebody's part in a present.
 *
 * @param amountMinor Null when they get the whole thing themselves.
 * @param paidBack Whether they gave the buyer their part.
 */
data class WishClaimDomain(
    val userId: String,
    val amountMinor: Long?,
    val buyer: Boolean = false,
    val paidBack: Boolean = false,
)
