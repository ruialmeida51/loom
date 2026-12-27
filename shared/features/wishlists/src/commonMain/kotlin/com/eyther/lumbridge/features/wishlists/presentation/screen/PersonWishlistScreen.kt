package com.eyther.lumbridge.features.wishlists.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.ToneNotice
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.joinedText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_chipping_in
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_deleted_note
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_get_it
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_own_idea
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_own_idea_alone
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_own_idea_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_received
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_secret_list
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_taken_down
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_their_empty
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_you_undo
import com.eyther.lumbridge.features.wishlists.presentation.components.RowChevron
import com.eyther.lumbridge.features.wishlists.presentation.components.WishRow
import com.eyther.lumbridge.features.wishlists.presentation.components.WishlistsPage
import com.eyther.lumbridge.features.wishlists.presentation.mapper.wishDetailText
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.PersonWishlistScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val GiverAvatarSize = 26.dp

/** Somebody else's list, where presents are taken without them ever knowing. */
@Composable
fun PersonWishlistScreen(
    viewModel: PersonWishlistScreenViewModelContract,
    onWish: (wishId: String) -> Unit,
    onIdea: (person: MemberDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    WishlistsPage(
        page = state.page,
        tag = "person_wishlist_content",
        onRefresh = viewModel::onRefresh,
        onDismissError = viewModel::onDismissError,
        onFeedbackDismissed = viewModel::onFeedbackDismissed,
    ) {
        personWishlistItems(
            name = state.person?.name.orEmpty(),
            wishes = state.wishes,
            received = state.received,
            members = state.page.members,
            coGivers = state.coGivers,
            userId = state.page.userId,
            currency = state.page.currency,
            busy = state.page.busy,
            canAddIdea = state.person != null,
            onWish = onWish,
            onTake = viewModel::onTakeWish,
            onRelease = viewModel::onReleaseWish,
            onIdea = { state.person?.let(onIdea) },
        )
    }
}

private fun LazyListScope.personWishlistItems(
    name: String,
    wishes: ImmutableList<WishDomain>,
    received: ImmutableList<WishDomain>,
    members: ImmutableList<MemberDomain>,
    coGivers: ImmutableList<MemberDomain>,
    userId: String,
    currency: String,
    busy: Boolean,
    canAddIdea: Boolean,
    onWish: (wishId: String) -> Unit,
    onTake: (wish: WishDomain) -> Unit,
    onRelease: (wish: WishDomain) -> Unit,
    onIdea: () -> Unit,
) {
    item(key = "secret") {
        ToneNotice(
            tone = LoomTone.ROSE,
            glyph = Glyph.EYE,
            text = stringResource(Res.string.wish_secret_list, name),
        )
    }
    if (wishes.isEmpty())
        item(key = "empty") {
            Text(
                text = stringResource(Res.string.wish_their_empty, name),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    else
        item(key = "wishes") {
            GroupedSurface {
                wishes.forEachIndexed { index, wish ->
                    if (index > 0) LoomDivider()
                    WishRow(
                        wish = wish,
                        detail = openWishText(wish = wish, currency = currency),
                        onClick = { onWish(wish.id) },
                    ) {
                        WishStatus(
                            wish = wish,
                            members = members,
                            userId = userId,
                            busy = busy,
                            onTake = { onTake(wish) },
                            onRelease = { onRelease(wish) },
                        )
                    }
                }
            }
        }
    item(key = "own_idea") {
        GroupedSurface {
            NavigationRow(
                modifier = Modifier.testTag("own_idea"),
                title = stringResource(Res.string.wish_own_idea, name),
                description = if (coGivers.isEmpty()) {
                    stringResource(Res.string.wish_own_idea_alone)
                } else {
                    stringResource(
                        Res.string.wish_own_idea_text,
                        joinedText(coGivers.map { it.name }),
                    )
                },
                glyph = Glyph.GIFT,
                glyphTone = LoomTone.LILAC,
                enabled = canAddIdea,
                onClick = onIdea,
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
                        WishRow(
                            wish = wish,
                            detail = wishDetailText(wish = wish, currency = currency),
                            onClick = { onWish(wish.id) },
                        ) {
                            RowChevron()
                        }
                    }
                }
            }
        }
    item(key = "note") {
        QuietNote(glyph = Glyph.BELL, text = stringResource(Res.string.wish_deleted_note, name))
    }
}

@Composable
private fun openWishText(wish: WishDomain, currency: String): String? =
    when {
        wish.removed -> stringResource(Res.string.wish_taken_down)
        wish.chippedIn && wish.priceMinor != null ->
            listOf(
                wish.priceMinor.toMoney(currency = currency).formattedShort(),
                stringResource(Res.string.wish_chipping_in, wish.claims.orEmpty().size),
            )
                .joinToString()
        else -> wishDetailText(wish = wish, currency = currency)
    }

@Composable
private fun WishStatus(
    wish: WishDomain,
    members: ImmutableList<MemberDomain>,
    userId: String,
    busy: Boolean,
    onTake: () -> Unit,
    onRelease: () -> Unit,
) {
    val givers = wish.claims.orEmpty().map { claim ->
        claim.userId to members.firstOrNull { it.id == claim.userId }
    }
    when {
        givers.isEmpty() ->
            LoomButton(
                modifier = Modifier.testTag("take_${wish.title}"),
                text = stringResource(Res.string.wish_get_it),
                compact = true,
                enabled = !busy,
                onClick = onTake,
            )
        !wish.chippedIn && wish.claimOf(userId = userId) != null ->
            LoomTonalButton(
                modifier = Modifier.testTag("release_${wish.title}"),
                text = stringResource(Res.string.wish_you_undo),
                compact = true,
                enabled = !busy,
                onClick = onRelease,
            )
        else ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                givers.forEach { (id, member) ->
                    MemberAvatar(
                        memberId = id,
                        name = member?.name,
                        picturePath = member?.avatarPath,
                        size = GiverAvatarSize,
                    )
                }
                givers.singleOrNull()?.second?.let { giver ->
                    Text(
                        modifier = Modifier.padding(start = LoomSpacing.extraSmall),
                        text = giver.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
    }
}
