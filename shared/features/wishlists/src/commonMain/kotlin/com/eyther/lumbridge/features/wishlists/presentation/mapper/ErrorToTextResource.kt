package com.eyther.lumbridge.features.wishlists.presentation.mapper

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.error_changed
import com.eyther.lumbridge.features.wishlists.generated.resources.error_invalid_birthday
import com.eyther.lumbridge.features.wishlists.generated.resources.error_invalid_link
import com.eyther.lumbridge.features.wishlists.generated.resources.error_invalid_price
import com.eyther.lumbridge.features.wishlists.generated.resources.error_no_price
import com.eyther.lumbridge.features.wishlists.generated.resources.error_not_found
import com.eyther.lumbridge.features.wishlists.generated.resources.error_revealed
import com.eyther.lumbridge.features.wishlists.generated.resources.error_taken
import com.eyther.lumbridge.features.wishlists.generated.resources.error_title_missing
import com.eyther.lumbridge.features.wishlists.generated.resources.error_too_early
import com.eyther.lumbridge.features.wishlists.generated.resources.error_too_many
import com.eyther.lumbridge.features.wishlists.generated.resources.error_too_much

fun AppError.toWishlistsTextResource(): TextResource =
    when (this) {
        is WishlistsError.TitleMissing ->
            TextResource.Resource(Res.string.error_title_missing)
        is WishlistsError.InvalidPrice ->
            TextResource.Resource(Res.string.error_invalid_price)
        is WishlistsError.InvalidLink ->
            TextResource.Resource(Res.string.error_invalid_link)
        is WishlistsError.Revealed ->
            TextResource.Resource(Res.string.error_revealed)
        is WishlistsError.Taken ->
            TextResource.Resource(Res.string.error_taken)
        is WishlistsError.NoPrice ->
            TextResource.Resource(Res.string.error_no_price)
        is WishlistsError.TooMuch ->
            TextResource.Resource(Res.string.error_too_much)
        is WishlistsError.TooEarly ->
            TextResource.Resource(Res.string.error_too_early)
        is WishlistsError.InvalidBirthday ->
            TextResource.Resource(Res.string.error_invalid_birthday)
        is WishlistsError.Changed ->
            TextResource.Resource(Res.string.error_changed)
        is WishlistsError.NotFound ->
            TextResource.Resource(Res.string.error_not_found)
        is WishlistsError.TooMany ->
            TextResource.Resource(Res.string.error_too_many)
        else -> toTextResource()
    }
