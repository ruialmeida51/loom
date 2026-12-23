package com.eyther.lumbridge.features.wishlists.data.network.mapper

import com.eyther.lumbridge.features.wishlists.data.network.model.request.SaveGiftIdeaRequest
import com.eyther.lumbridge.features.wishlists.data.network.model.request.SaveWishRequest
import com.eyther.lumbridge.features.wishlists.data.network.model.request.SaveWishlistProfileRequest
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain

internal fun WishDomain.toRequest(householdId: String): SaveWishRequest =
    SaveWishRequest(
        householdId = householdId,
        id = id,
        version = version,
        title = title,
        detail = detail,
        link = link,
        priceMinor = priceMinor,
    )

internal fun GiftIdeaDomain.toRequest(householdId: String): SaveGiftIdeaRequest =
    SaveGiftIdeaRequest(
        householdId = householdId,
        id = id,
        version = version,
        forUserId = forUserId,
        title = title,
        detail = detail,
        shared = shared,
        givenOn = givenOn?.toString(),
    )

internal fun WishlistProfileDomain.toRequest(householdId: String): SaveWishlistProfileRequest =
    SaveWishlistProfileRequest(
        householdId = householdId,
        birthdayMonth = birthday?.month,
        birthdayDay = birthday?.day,
        reminder = when (reminder) {
            BirthdayReminderDomain.BOTH -> "both"
            BirthdayReminderDomain.TWO_WEEKS -> "two_weeks"
            BirthdayReminderDomain.THREE_DAYS -> "three_days"
            BirthdayReminderDomain.OFF -> "off"
        },
        hiddenFrom = hiddenFrom.toList(),
    )
