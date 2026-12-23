package com.eyther.lumbridge.features.wishlists.domain.errors

import com.eyther.lumbridge.core.domain.errors.AppError

sealed class WishlistsError(cause: Throwable? = null) : AppError(cause) {
    class TitleMissing(cause: Throwable? = null) : WishlistsError(cause)

    class InvalidPrice(cause: Throwable? = null) : WishlistsError(cause)

    class InvalidLink(cause: Throwable? = null) : WishlistsError(cause)

    class Taken(cause: Throwable? = null) : WishlistsError(cause)

    class Revealed(cause: Throwable? = null) : WishlistsError(cause)

    class NoPrice(cause: Throwable? = null) : WishlistsError(cause)

    class TooMuch(cause: Throwable? = null) : WishlistsError(cause)

    class TooEarly(cause: Throwable? = null) : WishlistsError(cause)

    class InvalidBirthday(cause: Throwable? = null) : WishlistsError(cause)

    class Changed(cause: Throwable? = null) : WishlistsError(cause)

    class NotFound(cause: Throwable? = null) : WishlistsError(cause)

    class TooMany(cause: Throwable? = null) : WishlistsError(cause)
}
