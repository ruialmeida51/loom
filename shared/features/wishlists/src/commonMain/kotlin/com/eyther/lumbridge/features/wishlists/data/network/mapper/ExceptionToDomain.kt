package com.eyther.lumbridge.features.wishlists.data.network.mapper

import com.eyther.lumbridge.core.data.network.mapper.toAppError
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import io.github.jan.supabase.postgrest.exception.PostgrestRestException

internal fun Exception.toWishlistsError(): AppError {
    if (this !is PostgrestRestException || code != "P0001") return toAppError()
    return when (error) {
        "wishlists.taken" -> WishlistsError.Taken(cause = this)
        "wishlists.revealed" -> WishlistsError.Revealed(cause = this)
        "wishlists.no_price" -> WishlistsError.NoPrice(cause = this)
        "wishlists.too_much" -> WishlistsError.TooMuch(cause = this)
        "wishlists.too_early" -> WishlistsError.TooEarly(cause = this)
        "wishlists.invalid_birthday" -> WishlistsError.InvalidBirthday(cause = this)
        "wishlists.changed" -> WishlistsError.Changed(cause = this)
        "wishlists.not_found" -> WishlistsError.NotFound(cause = this)
        "wishlists.too_many" -> WishlistsError.TooMany(cause = this)
        else -> toAppError()
    }
}
