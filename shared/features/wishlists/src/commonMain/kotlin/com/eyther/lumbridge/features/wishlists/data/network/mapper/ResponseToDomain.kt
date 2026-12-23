package com.eyther.lumbridge.features.wishlists.data.network.mapper

import com.eyther.lumbridge.features.wishlists.data.network.model.response.GiftIdeaResponse
import com.eyther.lumbridge.features.wishlists.data.network.model.response.WishResponse
import com.eyther.lumbridge.features.wishlists.data.network.model.response.WishlistProfileResponse
import com.eyther.lumbridge.features.wishlists.data.network.model.response.WishlistsResponse
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishClaimDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

internal fun WishlistsResponse.toDomain(timeZone: TimeZone): WishlistsDomain =
    WishlistsDomain(
        profiles = profiles.map { it.toDomain() },
        wishes = wishes.map { it.toDomain(timeZone = timeZone) },
        ideas = ideas.map { it.toDomain() },
    )

private fun WishlistProfileResponse.toDomain(): WishlistProfileDomain =
    WishlistProfileDomain(
        userId = userId,
        birthday = birthdayMonth?.let { month ->
            birthdayDay?.let { day -> BirthdayDomain(month = month, day = day) }
        },
        visible = visible,
        reminder = when (reminder) {
            "two_weeks" -> BirthdayReminderDomain.TWO_WEEKS
            "three_days" -> BirthdayReminderDomain.THREE_DAYS
            "off" -> BirthdayReminderDomain.OFF
            else -> BirthdayReminderDomain.BOTH
        },
        hiddenFrom = hiddenFrom.orEmpty().toSet(),
    )

private fun WishResponse.toDomain(timeZone: TimeZone): WishDomain =
    WishDomain(
        id = id,
        ownerId = ownerId,
        title = title,
        detail = detail,
        link = link,
        priceMinor = priceMinor,
        createdOn = Instant.parse(createdAt).toLocalDateTime(timeZone).date,
        received = received,
        removed = removed,
        revealed = revealed,
        canReveal = canReveal == true,
        claims = claims?.map { claim ->
            WishClaimDomain(
                userId = claim.userId,
                amountMinor = claim.amountMinor,
                buyer = claim.buyer,
                paidBack = claim.paidBack,
            )
        },
        version = version,
    )

private fun GiftIdeaResponse.toDomain(): GiftIdeaDomain =
    GiftIdeaDomain(
        id = id,
        authorId = authorId,
        forUserId = forUserId,
        title = title,
        detail = detail,
        shared = shared,
        givenOn = givenOn?.let(LocalDate::parse),
        version = version,
    )
