package com.eyther.lumbridge.features.feed.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.feed.domain.model.FeedSubscriptionDomain
import kotlinx.datetime.LocalDate

/** @param lastLoadedOn The last day it loaded; null when it never has. */
@Immutable
data class FeedSubscriptionUi(
    val subscription: FeedSubscriptionDomain,
    val lastLoadedOn: LocalDate?,
    val today: LocalDate,
)
