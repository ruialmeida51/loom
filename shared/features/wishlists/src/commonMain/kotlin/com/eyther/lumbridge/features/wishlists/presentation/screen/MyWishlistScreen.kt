package com.eyther.lumbridge.features.wishlists.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.joinedText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_add
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_everyone_sees
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_from
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_have_it
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_have_it_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_kept_secret
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_kept_secret_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_my_empty_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_my_empty_title
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_nobody_sees
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_received
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_who_sees
import com.eyther.lumbridge.features.wishlists.presentation.components.RowChevron
import com.eyther.lumbridge.features.wishlists.presentation.components.WishRow
import com.eyther.lumbridge.features.wishlists.presentation.components.WishlistsPage
import com.eyther.lumbridge.features.wishlists.presentation.mapper.wishDetailText
import com.eyther.lumbridge.features.wishlists.presentation.model.MyWishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.MyWishlistScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** The signed-in person's own list, which never lets on that anything was taken. */
@Composable
fun MyWishlistScreen(viewModel: MyWishlistScreenViewModelContract) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    WishlistsPage(
        page = state.page,
        tag = "my_wishlist_content",
        onRefresh = viewModel::onRefresh,
        onDismissError = viewModel::onDismissError,
        onFeedbackDismissed = viewModel::onFeedbackDismissed,
        showsActionError = state.sheet == null && state.deleting == null,
        bottom = {
            LoomButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
                    .testTag("add_wish"),
                text = stringResource(Res.string.wish_add),
                glyph = Glyph.PLUS,
                onClick = viewModel::onAddWish,
            )
        },
    ) {
        myWishlistItems(
            wishes = state.wishes,
            received = state.received,
            members = state.page.members,
            viewers = state.viewers,
            othersCount = state.page.others.size,
            currency = state.page.currency,
            onWish = viewModel::onEditWish,
            onSheet = viewModel::onSheet,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.page.busy,
            confirmationTag = "confirm_delete_wish",
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
            error = state.page.actionError,
        )
    }
}

private fun LazyListScope.myWishlistItems(
    wishes: ImmutableList<WishDomain>,
    received: ImmutableList<WishDomain>,
    members: ImmutableList<MemberDomain>,
    viewers: ImmutableList<MemberDomain>,
    othersCount: Int,
    currency: String,
    onWish: (wish: WishDomain) -> Unit,
    onSheet: (sheet: MyWishlistSheetUi) -> Unit,
) {
    if (wishes.isEmpty())
        item(key = "empty") {
            DrawnEmptyState(
                drawing = LoomDrawing.GIFT,
                tone = LoomTone.ROSE,
                title = stringResource(Res.string.wish_my_empty_title),
                description = stringResource(Res.string.wish_my_empty_text),
            )
        }
    else {
        item(key = "wishes") {
            GroupedSurface {
                wishes.forEachIndexed { index, wish ->
                    if (index > 0) LoomDivider()
                    WishRow(
                        wish = wish,
                        detail = wishDetailText(wish = wish, currency = currency),
                        onClick = { onWish(wish) },
                    ) {
                        RowChevron()
                    }
                }
            }
        }
        item(key = "secret") { KeptSecretCard() }
    }
    item(key = "settings") {
        GroupedSurface {
            if (wishes.isNotEmpty() || received.isNotEmpty()) {
                NavigationRow(
                    modifier = Modifier.testTag("already_have_it"),
                    title = stringResource(Res.string.wish_have_it),
                    description = stringResource(Res.string.wish_have_it_text),
                    glyph = Glyph.CHECK,
                    glyphTone = LoomTone.MINT,
                    onClick = { onSheet(MyWishlistSheetUi.Received) },
                )
                LoomDivider()
            }
            NavigationRow(
                modifier = Modifier.testTag("who_sees"),
                title = stringResource(Res.string.wish_who_sees),
                description = when {
                    viewers.isEmpty() -> stringResource(Res.string.wish_nobody_sees)
                    // Two names fit a line; a full house is easier said whole.
                    viewers.size == othersCount && othersCount > 2 ->
                        stringResource(Res.string.wish_everyone_sees)
                    else -> joinedText(viewers.map { it.name })
                },
                glyph = Glyph.HOUSEHOLD,
                glyphTone = LoomTone.MINT,
                trailingGlyph = Glyph.CHEVRON_DOWN,
                onClick = { onSheet(MyWishlistSheetUi.Visibility) },
            )
        }
    }
    if (received.isNotEmpty())
        item(key = "received") {
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                GroupHeading(text = stringResource(Res.string.wish_received))
                GroupedSurface {
                    received.forEachIndexed { index, wish ->
                        if (index > 0) LoomDivider()
                        NavigationRow(
                            title = wish.title,
                            description = wish.claims?.let { claims ->
                                stringResource(
                                    Res.string.wish_from,
                                    joinedText(
                                        claims.mapNotNull { claim ->
                                            members.firstOrNull { it.id == claim.userId }?.name
                                        },
                                    ),
                                )
                            },
                            glyph = Glyph.GIFT,
                            glyphTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = { onWish(wish) },
                        )
                    }
                }
            }
        }
}

@Composable
private fun KeptSecretCard() {
    LoomCard(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            LoomIcon(modifier = Modifier.size(18.dp), glyph = Glyph.LOCK, decorative = true)
            Text(
                text = stringResource(Res.string.wish_kept_secret),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Text(
            text = stringResource(Res.string.wish_kept_secret_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
