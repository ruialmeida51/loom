package com.eyther.lumbridge.features.wishlists.presentation.mapper

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError

/** Null for a price left empty. */
internal fun String.toPriceMinor(currency: String): Long? {
    if (isBlank()) return null
    val typed = this
    return when (val price = safeCall { MoneyDomain.parse(text = typed, currency = currency) }) {
        is AppResult.Success -> price.value.minorUnits
        is AppResult.Failure -> throw WishlistsError.InvalidPrice(cause = price.error)
    }
}
