package com.eyther.lumbridge.features.wishlists.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.AmountBar
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSoftButton
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.ToneNotice
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.MemberPickerRow
import com.eyther.lumbridge.features.wishlists.domain.model.WishClaimDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_all_there
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_buys
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_change_part
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_chip_in
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_choose_buyer
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_get_it
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_gone
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_i_paid
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_let_go
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_nobody_buys
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_nobody_yet
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_open_link
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_other_gets
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_paid
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_paid_you
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_pay_back
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_promised
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_one
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_others
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_removed_notice
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_reveal
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_reveal_after
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_reveal_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_revealed
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_secret_money
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_secret_news
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_secret_notice
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_secret_owes
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_secret_title
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_to_go
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_undo
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_you
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_you_buy
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_you_get
import com.eyther.lumbridge.features.wishlists.presentation.components.WishlistsPage
import com.eyther.lumbridge.features.wishlists.presentation.mapper.wishDetailText
import com.eyther.lumbridge.features.wishlists.presentation.model.WishActionUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val GiverAvatarSize = 32.dp

/** One wish of somebody else's: who is getting it, who pays what, and how it stays a secret. */
@Composable
fun WishScreen(viewModel: WishScreenViewModelContract) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val page = state.page
    val wish = state.wish
    val links = LocalUriHandler.current
    WishlistsPage(
        page = page,
        tag = "wish_content",
        onRefresh = viewModel::onRefresh,
        onDismissError = viewModel::onDismissError,
        onFeedbackDismissed = viewModel::onFeedbackDismissed,
        showsActionError = state.partInput == null && !state.asksToReveal,
        bottom = {
            if (wish != null)
                WishActions(
                    wish = wish,
                    members = page.members,
                    userId = page.userId,
                    acting = state.acting,
                    enabled = !page.busy,
                    onTake = viewModel::onTakeWish,
                    onRelease = viewModel::onReleaseWish,
                    onChipIn = viewModel::onChipIn,
                    onRemind = viewModel::onRemindGivers,
                )
        },
    ) {
        if (wish == null)
            item(key = "gone") {
                Text(
                    text = stringResource(Res.string.wish_gone),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        else
            wishItems(
                wish = wish,
                ownerName = state.owner?.name.orEmpty(),
                birthday = page.lists.profile(userId = wish.ownerId).birthday?.next(page.today),
                members = page.members,
                userId = page.userId,
                currency = page.currency,
                busy = page.busy,
                // An address that opens nothing, such as one typed by hand, is left alone.
                onLink = { runCatching { links.openUri(wish.link) } },
                onBuyer = viewModel::onBuyer,
                onPaidBack = viewModel::onPaidBack,
                onReveal = viewModel::onReveal,
            )
    }
    state.revealConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.page.busy,
            confirmationTag = "confirm_reveal_wish",
            onConfirm = viewModel::onConfirmReveal,
            onDismiss = viewModel::onDismissReveal,
            error = state.page.actionError,
        )
    }
}

private fun LazyListScope.wishItems(
    wish: WishDomain,
    ownerName: String,
    birthday: LocalDate?,
    members: ImmutableList<MemberDomain>,
    userId: String,
    currency: String,
    busy: Boolean,
    onLink: () -> Unit,
    onBuyer: (userId: String) -> Unit,
    onPaidBack: (paid: Boolean) -> Unit,
    onReveal: () -> Unit,
) {
    if (wish.removed)
        item(key = "removed") {
            ToneNotice(
                tone = LoomTone.PEACH,
                glyph = Glyph.BELL,
                text = stringResource(Res.string.wish_removed_notice, ownerName),
            )
        }
    item(key = "givers") {
        if (wish.chippedIn)
            PromisedCard(wish = wish, members = members, userId = userId, currency = currency)
        else GiverCard(wish = wish, members = members, userId = userId, currency = currency)
    }
    if (wish.link.isNotEmpty())
        item(key = "link") {
            GroupedSurface {
                NavigationRow(
                    title = stringResource(Res.string.wish_open_link),
                    glyph = Glyph.GLOBE,
                    onClick = onLink,
                )
            }
        }
    val mine = wish.claimOf(userId = userId)
    if (wish.chippedIn && mine != null)
        item(key = "buying") {
            BuyingRows(
                wish = wish,
                mine = mine,
                members = members,
                userId = userId,
                currency = currency,
                busy = busy,
                onBuyer = onBuyer,
                onPaidBack = onPaidBack,
            )
        }
    item(key = "secret") { SecretCard(ownerName = ownerName) }
    when {
        wish.revealed ->
            item(key = "revealed") {
                QuietNote(
                    glyph = Glyph.GIFT,
                    text = stringResource(Res.string.wish_revealed, ownerName),
                )
            }
        wish.canReveal && mine != null ->
            item(key = "reveal") {
                GroupedSurface {
                    NavigationRow(
                        modifier = Modifier.testTag("reveal_wish"),
                        title = stringResource(Res.string.wish_reveal, ownerName),
                        description = stringResource(Res.string.wish_reveal_text),
                        glyph = Glyph.GIFT,
                        glyphTone = LoomTone.ROSE,
                        enabled = !busy,
                        onClick = onReveal,
                    )
                }
            }
        wish.taken && birthday != null ->
            item(key = "reveal_later") {
                QuietNote(
                    glyph = Glyph.GIFT,
                    text = stringResource(
                        Res.string.wish_reveal_after,
                        calendarDateText(day = birthday.day, month = birthday.month),
                        ownerName,
                    ),
                )
            }
    }
}

@Composable
private fun GiverCard(
    wish: WishDomain,
    members: ImmutableList<MemberDomain>,
    userId: String,
    currency: String,
) {
    val giver = wish.claims?.firstOrNull()
    val name = members.firstOrNull { it.id == giver?.userId }?.name
    LoomCard(verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall)) {
        Text(
            text = when {
                giver == null -> stringResource(Res.string.wish_nobody_yet)
                giver.userId == userId -> stringResource(Res.string.wish_you_get)
                else -> stringResource(Res.string.wish_other_gets, name.orEmpty())
            },
            style = MaterialTheme.typography.titleLarge,
        )
        wishDetailText(wish = wish, currency = currency)?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PromisedCard(
    wish: WishDomain,
    members: ImmutableList<MemberDomain>,
    userId: String,
    currency: String,
) {
    val price = wish.priceMinor ?: wish.promisedMinor
    val left = maxOf(price - wish.promisedMinor, 0)
    LoomCard {
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            Text(
                modifier = Modifier.alignByBaseline(),
                text = wish.promisedMinor.toMoney(currency = currency).formattedShort(),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                modifier = Modifier.alignByBaseline(),
                text = stringResource(
                    Res.string.wish_promised,
                    price.toMoney(currency = currency).formattedShort(),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AmountBar(
            fraction = if (price == 0L) 0f else wish.promisedMinor.toFloat() / price,
            color = MaterialTheme.colorScheme.primary,
            height = 12.dp,
        )
        wish.claims.orEmpty().forEach { claim ->
            GiverRow(
                claim = claim,
                member = members.firstOrNull { it.id == claim.userId },
                isYou = claim.userId == userId,
                currency = currency,
            )
        }
        Text(
            text = if (left == 0L) stringResource(Res.string.wish_all_there)
            else
                stringResource(
                    Res.string.wish_to_go,
                    left.toMoney(currency = currency).formatted(),
                ),
            style = MaterialTheme.typography.titleSmall,
            color = if (left == 0L) MaterialTheme.colorScheme.primary
            else LoomColors.tone(LoomTone.PEACH).content,
        )
    }
}

@Composable
private fun GiverRow(
    claim: WishClaimDomain,
    member: MemberDomain?,
    isYou: Boolean,
    currency: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        MemberAvatar(
            memberId = claim.userId,
            name = member?.name,
            picturePath = member?.avatarPath,
            size = GiverAvatarSize,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isYou) stringResource(Res.string.wish_you) else member?.name.orEmpty(),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (claim.paidBack)
                Text(
                    text = stringResource(Res.string.wish_paid),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
        }
        Text(
            text = (claim.amountMinor ?: 0).toMoney(currency = currency).formatted(),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

/** Who goes to the shop, and whether the others gave them their part. */
@Composable
private fun BuyingRows(
    wish: WishDomain,
    mine: WishClaimDomain,
    members: ImmutableList<MemberDomain>,
    userId: String,
    currency: String,
    busy: Boolean,
    onBuyer: (userId: String) -> Unit,
    onPaidBack: (paid: Boolean) -> Unit,
) {
    val buyer = wish.claims
        ?.firstOrNull { it.buyer }
        ?.let { claim -> members.firstOrNull { it.id == claim.userId } }
    val part = (mine.amountMinor ?: 0).toMoney(currency = currency).formatted()
    GroupedSurface {
        MemberPickerRow(
            modifier = Modifier.testTag("wish_buyer"),
            title = when {
                buyer == null -> stringResource(Res.string.wish_choose_buyer)
                buyer.id == userId -> stringResource(Res.string.wish_you_buy)
                else -> stringResource(Res.string.wish_buys, buyer.name)
            },
            label = when {
                buyer == null -> stringResource(Res.string.wish_nobody_buys)
                buyer.id == userId -> stringResource(Res.string.wish_paid_you)
                else -> stringResource(Res.string.wish_pay_back, buyer.name, part)
            },
            members = wish.claims.orEmpty().mapNotNull { claim ->
                members.firstOrNull { it.id == claim.userId }
            },
            selectedId = buyer?.id.orEmpty(),
            currentUserId = userId,
            enabled = !busy,
            onSelected = onBuyer,
        )
        if (buyer != null && buyer.id != userId) {
            LoomDivider()
            SwitchRow(
                modifier = Modifier.testTag("wish_paid_back"),
                title = stringResource(Res.string.wish_i_paid, buyer.name),
                description = part,
                glyph = Glyph.MONEY,
                checked = mine.paidBack,
                enabled = !busy,
                onCheckedChange = onPaidBack,
            )
        }
    }
}

@Composable
private fun SecretCard(ownerName: String) {
    val tone = LoomColors.tone(LoomTone.ROSE)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = tone.container,
        contentColor = tone.content,
    ) {
        Column(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                LoomIcon(
                    modifier = Modifier.size(20.dp),
                    glyph = Glyph.EYE,
                    tint = tone.content,
                    decorative = true,
                )
                Text(
                    text = stringResource(Res.string.wish_secret_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            listOf(
                stringResource(Res.string.wish_secret_money),
                stringResource(Res.string.wish_secret_owes, ownerName),
                stringResource(Res.string.wish_secret_notice, ownerName),
                stringResource(Res.string.wish_secret_news),
            )
                .forEach { promise ->
                    Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                        LoomIcon(
                            modifier = Modifier.padding(top = 2.dp).size(16.dp),
                            glyph = Glyph.CHECK,
                            tint = tone.content,
                            decorative = true,
                        )
                        Text(text = promise, style = MaterialTheme.typography.bodyMedium)
                    }
                }
        }
    }
}

@Composable
private fun WishActions(
    wish: WishDomain,
    members: ImmutableList<MemberDomain>,
    userId: String,
    acting: WishActionUi?,
    enabled: Boolean,
    onTake: () -> Unit,
    onRelease: () -> Unit,
    onChipIn: () -> Unit,
    onRemind: () -> Unit,
) {
    val mine = wish.claimOf(userId = userId)
    // A present already given or shown stays with whoever got it.
    val open = !wish.removed && !wish.received && !wish.revealed
    val canChipIn = open && wish.openMinor(userId = userId) > 0
    when {
        mine != null && wish.chippedIn && canChipIn ->
            OwnPartActions(
                others = wish.othersClaims(userId = userId).toImmutableList(),
                members = members,
                acting = acting,
                enabled = enabled,
                onChipIn = onChipIn,
                onRemind = onRemind,
            )
        mine != null ->
            ActionsRow {
                LoomTonalButton(
                    modifier = Modifier.fillMaxWidth().testTag("release_wish"),
                    text = stringResource(
                        if (open && !wish.chippedIn) Res.string.wish_undo
                        else Res.string.wish_let_go,
                    ),
                    loading = acting == WishActionUi.RELEASE,
                    enabled = enabled,
                    onClick = onRelease,
                )
            }
        open && !wish.taken ->
            ActionsRow {
                LoomButton(
                    modifier = Modifier.weight(1f).testTag("take_wish"),
                    text = stringResource(Res.string.wish_get_it),
                    loading = acting == WishActionUi.TAKE,
                    enabled = enabled,
                    onClick = onTake,
                )
                if (canChipIn)
                    LoomSoftButton(
                        modifier = Modifier.testTag("chip_in"),
                        text = stringResource(Res.string.wish_chip_in),
                        enabled = enabled,
                        onClick = onChipIn,
                    )
            }
        wish.chippedIn && canChipIn ->
            ActionsRow {
                LoomButton(
                    modifier = Modifier.fillMaxWidth().testTag("chip_in"),
                    text = stringResource(Res.string.wish_chip_in),
                    enabled = enabled,
                    onClick = onChipIn,
                )
            }
        // Somebody else is getting it, or it was given: there is nothing left to do.
        else -> Unit
    }
}

@Composable
private fun OwnPartActions(
    others: ImmutableList<WishClaimDomain>,
    members: ImmutableList<MemberDomain>,
    acting: WishActionUi?,
    enabled: Boolean,
    onChipIn: () -> Unit,
    onRemind: () -> Unit,
) {
    val onlyOther = others.singleOrNull()?.let { claim ->
        members.firstOrNull { it.id == claim.userId }
    }
    ActionsRow {
        LoomButton(
            modifier = Modifier.weight(1f).testTag("chip_in"),
            text = stringResource(Res.string.wish_change_part),
            enabled = enabled,
            onClick = onChipIn,
        )
        if (others.isNotEmpty())
            LoomSoftButton(
                modifier = Modifier.testTag("remind_givers"),
                text = if (onlyOther == null) stringResource(Res.string.wish_remind_others)
                else stringResource(Res.string.wish_remind_one, onlyOther.name),
                loading = acting == WishActionUi.REMIND,
                enabled = enabled,
                onClick = onRemind,
            )
    }
}

@Composable
private fun ActionsRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.padding(
            horizontal = LoomSpacing.content,
            vertical = LoomSpacing.medium,
        ),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        content = content,
    )
}
