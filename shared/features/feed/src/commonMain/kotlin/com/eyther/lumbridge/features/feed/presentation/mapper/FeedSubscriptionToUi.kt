package com.eyther.lumbridge.features.feed.presentation.mapper

import com.eyther.lumbridge.features.feed.domain.model.FeedSubscriptionDomain
import com.eyther.lumbridge.features.feed.presentation.model.FeedSubscriptionUi
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

internal fun FeedSubscriptionDomain.toUi(today: LocalDate): FeedSubscriptionUi =
    FeedSubscriptionUi(
        subscription = this,
        lastLoadedOn = lastFetchedAt?.toLocalDateTime(TimeZone.currentSystemDefault())?.date,
        today = today,
    )
