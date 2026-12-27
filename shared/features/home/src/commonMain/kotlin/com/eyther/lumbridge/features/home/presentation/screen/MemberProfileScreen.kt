package com.eyther.lumbridge.features.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.presentation.components.PayWithSection
import com.eyther.lumbridge.features.expenses.presentation.model.PayOptionsUi
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_former_member
import com.eyther.lumbridge.features.home.generated.resources.house_member
import com.eyther.lumbridge.features.home.generated.resources.house_owner
import com.eyther.lumbridge.features.home.generated.resources.member_profile_from_account
import com.eyther.lumbridge.features.home.generated.resources.member_profile_gone
import com.eyther.lumbridge.features.home.generated.resources.member_profile_no_payment
import com.eyther.lumbridge.features.home.generated.resources.member_profile_no_payment_detail
import com.eyther.lumbridge.features.home.generated.resources.member_profile_no_tasks
import com.eyther.lumbridge.features.home.generated.resources.member_profile_no_tasks_detail
import com.eyther.lumbridge.features.home.generated.resources.member_profile_owes
import com.eyther.lumbridge.features.home.generated.resources.member_profile_owes_you
import com.eyther.lumbridge.features.home.generated.resources.member_profile_payment
import com.eyther.lumbridge.features.home.generated.resources.member_profile_payment_failed
import com.eyther.lumbridge.features.home.generated.resources.member_profile_payment_failed_detail
import com.eyther.lumbridge.features.home.generated.resources.member_profile_settled
import com.eyther.lumbridge.features.home.generated.resources.member_profile_settled_detail
import com.eyther.lumbridge.features.home.generated.resources.member_profile_tasks
import com.eyther.lumbridge.features.home.generated.resources.member_profile_you_owe
import com.eyther.lumbridge.features.home.generated.resources.ui_try_again
import com.eyther.lumbridge.features.home.presentation.components.HomeTaskRow
import com.eyther.lumbridge.features.home.presentation.model.HomeTaskUi
import com.eyther.lumbridge.features.home.presentation.model.MemberSettlementUi
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.MemberProfileScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val ProfileAvatarSize = 104.dp
private val RowTileSize = 40.dp // As in the rows of the cards below.

/**
 * A housemate's profile from household details: their picture, how to pay them, where they stand
 * on the everyday account and what is assigned to them. [onTasks] opens Tasks, and [feedback] says
 * what an owner just changed about them.
 */
@Composable
fun MemberProfileScreen(
    viewModel: MemberProfileScreenViewModelContract,
    onRefresh: () -> Unit,
    onTasks: () -> Unit,
    feedback: TextResource?,
    onFeedbackDismissed: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val profile = state.profile
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = {
            viewModel.onRetry()
            onRefresh()
        },
        snackbarHost = {
            SuccessSnackbar(message = feedback, onDismiss = onFeedbackDismissed)
        },
    ) {
        InnerMemberProfileScreen(
            memberId = profile?.member?.id.orEmpty(),
            name = profile?.member?.name.orEmpty(),
            avatarPath = profile?.member?.avatarPath,
            isOwner = profile?.member?.isOwner == true,
            loading = state.loading,
            missing = state.missing,
            error = state.loadError,
            settlements = state.settlements,
            payOptions = state.payOptions,
            paymentFailed = state.paymentFailed,
            tasks = state.tasks,
            onRetry = viewModel::onRetry,
            onTasks = onTasks,
        )
    }
}

@Composable
private fun InnerMemberProfileScreen(
    memberId: String,
    name: String,
    avatarPath: String?,
    isOwner: Boolean,
    loading: Boolean,
    missing: Boolean,
    error: TextResource?,
    settlements: ImmutableList<MemberSettlementUi>,
    payOptions: PayOptionsUi?,
    paymentFailed: Boolean,
    tasks: ImmutableList<HomeTaskUi>,
    onRetry: () -> Unit,
    onTasks: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("member_profile"),
        contentPadding = rootContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        error?.let { message ->
            item(key = "error") {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    retryText = stringResource(Res.string.ui_try_again),
                )
            }
        }
        when {
            loading -> item(key = "loading") { LoadingCard() }
            missing ->
                item(key = "missing") {
                    Text(
                        stringResource(Res.string.member_profile_gone),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            memberId.isNotEmpty() -> {
                item(key = "header") {
                    ProfileHeader(
                        memberId = memberId,
                        name = name,
                        avatarPath = avatarPath,
                        isOwner = isOwner,
                    )
                }
                item(key = "balance") {
                    BalanceSection(
                        memberId = memberId,
                        name = name,
                        avatarPath = avatarPath,
                        settlements = settlements,
                    )
                }
                item(key = "payment") {
                    PaymentSection(name = name, payOptions = payOptions, failed = paymentFailed)
                }
                item(key = "tasks") {
                    TasksSection(name = name, tasks = tasks, onTasks = onTasks)
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    memberId: String,
    name: String,
    avatarPath: String?,
    isOwner: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        MemberAvatar(
            modifier = Modifier.testTag("member_profile_picture"),
            memberId = memberId,
            name = name,
            picturePath = avatarPath,
            size = ProfileAvatarSize,
        )
        Text(
            modifier = Modifier.semantics { heading() },
            text = name,
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = stringResource(
                if (isOwner) Res.string.house_owner else Res.string.house_member,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** What they still have to settle, on one soft card. */
@Composable
private fun BalanceSection(
    memberId: String,
    name: String,
    avatarPath: String?,
    settlements: ImmutableList<MemberSettlementUi>,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("member_balance"),
        shape = MaterialTheme.shapes.large,
        color = LoomColors.tone(LoomTone.MINT).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            if (settlements.isEmpty())
                IconTile(
                    glyph = Glyph.MONEY,
                    size = RowTileSize,
                    tone = LoomTone.MINT,
                    raised = true,
                )
            else
                MemberAvatar(memberId = memberId, name = name, picturePath = avatarPath)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                if (settlements.isEmpty())
                    RowText(
                        title = stringResource(Res.string.member_profile_settled),
                        detail = stringResource(Res.string.member_profile_settled_detail),
                    )
                settlements.forEach { settlement -> SettlementRow(settlement = settlement) }
            }
        }
    }
}

@Composable
private fun SettlementRow(settlement: MemberSettlementUi) {
    val former = stringResource(Res.string.home_former_member)
    val text = when {
        settlement.fromIsYou ->
            stringResource(Res.string.member_profile_you_owe, settlement.toName ?: former)
        settlement.toIsYou ->
            stringResource(Res.string.member_profile_owes_you, settlement.fromName ?: former)
        else ->
            stringResource(
                Res.string.member_profile_owes,
                settlement.fromName ?: former,
                settlement.toName ?: former,
            )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        RowText(
            modifier = Modifier.weight(1f),
            title = text,
            detail = stringResource(Res.string.member_profile_from_account),
        )
        Text(
            text = settlement.amount,
            style = MaterialTheme.typography.titleLarge,
            color = when {
                settlement.fromIsYou -> MaterialTheme.colorScheme.error
                settlement.toIsYou -> LoomColors.positive
                else -> MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

@Composable
private fun RowText(title: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** How to pay them. When you owe them, PayPal opens with that amount filled in. */
@Composable
private fun PaymentSection(name: String, payOptions: PayOptionsUi?, failed: Boolean) {
    TitledGroup(
        modifier = Modifier.padding(top = LoomSpacing.small),
        title = stringResource(Res.string.member_profile_payment, name),
    ) {
        if (payOptions != null)
            PayWithSection(
                modifier = Modifier.testTag("member_payment"),
                options = payOptions,
                title = null,
                hint = null,
            )
        else
            GroupedSurface(modifier = Modifier.testTag("member_no_payment")) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = LoomSpacing.content,
                        vertical = LoomSpacing.medium,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
                ) {
                    IconTile(
                        glyph = Glyph.MONEY,
                        size = RowTileSize,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    RowText(
                        title = stringResource(
                            if (failed) Res.string.member_profile_payment_failed
                            else Res.string.member_profile_no_payment,
                        ),
                        detail = if (failed) {
                            stringResource(Res.string.member_profile_payment_failed_detail)
                        } else {
                            stringResource(Res.string.member_profile_no_payment_detail, name)
                        },
                    )
                }
            }
    }
}

@Composable
private fun TasksSection(
    name: String,
    tasks: ImmutableList<HomeTaskUi>,
    onTasks: () -> Unit,
) {
    TitledGroup(
        modifier = Modifier.padding(top = LoomSpacing.small),
        title = stringResource(Res.string.member_profile_tasks, name),
    ) {
        GroupedSurface(modifier = Modifier.testTag("member_tasks")) {
            if (tasks.isEmpty())
                NavigationRow(
                    title = stringResource(Res.string.member_profile_no_tasks),
                    description = stringResource(
                        Res.string.member_profile_no_tasks_detail,
                        name,
                    ),
                    glyph = Glyph.TASKS,
                    glyphTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onTasks,
                )
            tasks.forEachIndexed { index, task ->
                if (index > 0) LoomDivider()
                HomeTaskRow(task = task, onClick = onTasks)
            }
        }
    }
}
