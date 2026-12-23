package com.eyther.lumbridge.features.feed.domain.model

import kotlin.time.Instant

/**
 * A followed source exists independently of whether its publisher has returned any articles.
 *
 * @param lastLoadedAt When its publisher last answered; attempts that failed do not count.
 */
data class FeedSubscriptionDomain(
    val id: String,
    val url: String,
    val publisher: String,
    val lastLoadedAt: Instant?,
    val status: FeedSubscriptionStatusDomain,
)
