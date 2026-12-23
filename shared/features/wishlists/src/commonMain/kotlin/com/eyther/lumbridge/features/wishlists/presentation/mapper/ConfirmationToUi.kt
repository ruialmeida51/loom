package com.eyther.lumbridge.features.wishlists.presentation.mapper

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_cancel
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_delete
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_delete_idea_message
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_delete_idea_title
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_delete_message
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_delete_title
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_reveal_confirm
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_reveal_message
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_reveal_title
import org.jetbrains.compose.resources.StringResource

internal fun deleteWishConfirmation(wish: WishDomain): DestructiveConfirmationUi =
    confirmationUi(
        title = Res.string.wish_delete_title,
        message = Res.string.wish_delete_message,
        subject = wish.title,
        confirm = Res.string.wish_delete,
    )

internal fun deleteIdeaConfirmation(idea: GiftIdeaDomain): DestructiveConfirmationUi =
    confirmationUi(
        title = Res.string.wish_delete_idea_title,
        message = Res.string.wish_delete_idea_message,
        subject = idea.title,
        confirm = Res.string.wish_delete,
    )

internal fun revealWishConfirmation(ownerName: String): DestructiveConfirmationUi =
    confirmationUi(
        title = Res.string.wish_reveal_title,
        message = Res.string.wish_reveal_message,
        subject = ownerName,
        confirm = Res.string.wish_reveal_confirm,
    )

private fun confirmationUi(
    title: StringResource,
    message: StringResource,
    subject: String,
    confirm: StringResource,
): DestructiveConfirmationUi =
    DestructiveConfirmationUi(
        title = TextResource.Resource(title),
        message = TextResource.Resource(message, args = listOf(subject)),
        confirmText = TextResource.Resource(confirm),
        cancelText = TextResource.Resource(Res.string.wish_cancel),
    )
