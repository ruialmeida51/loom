package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.drawing.Drawing
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.share.rememberTextSharer
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.former_member
import com.eyther.lumbridge.features.expenses.generated.resources.settle_done_own_message
import com.eyther.lumbridge.features.expenses.generated.resources.settle_done_title
import com.eyther.lumbridge.features.expenses.generated.resources.settle_for_account
import com.eyther.lumbridge.features.expenses.generated.resources.settle_hint
import com.eyther.lumbridge.features.expenses.generated.resources.settle_pay
import com.eyther.lumbridge.features.expenses.generated.resources.settle_remind
import com.eyther.lumbridge.features.expenses.presentation.components.HandleBalanceShare
import com.eyther.lumbridge.features.expenses.presentation.components.MoneySnackbar
import com.eyther.lumbridge.features.expenses.presentation.components.OwnBalance
import com.eyther.lumbridge.features.expenses.presentation.components.SettlementAction
import com.eyther.lumbridge.features.expenses.presentation.components.SettlementSuggestionCard
import com.eyther.lumbridge.features.expenses.presentation.mapper.accountLabel
import com.eyther.lumbridge.features.expenses.presentation.mapper.reminderShareText
import com.eyther.lumbridge.features.expenses.presentation.model.BalanceSummaryUi
import com.eyther.lumbridge.features.expenses.presentation.model.SuggestedRepaymentUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val PiggyWidth = 96.dp

/**
 * The reader's own repayments in the chosen account. One tap records all of one; [onOpen] opens
 * it as a payment instead, for part of it, another day, or to see how to pay.
 */
@Composable
fun SettleUpScreen(
    viewModel: ExpensesScreenViewModelContract,
    onOpen: (suggestion: SuggestedSettlementDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleBalanceShare(state = state, onHandled = viewModel::onShareHandled)
    val share = rememberTextSharer()
    val scope = rememberCoroutineScope()
    val accountName = state.account?.let { accountLabel(it) }.orEmpty()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            MoneySnackbar(
                message = state.successMessage,
                canUndo = state.undoPayment != null,
                busy = state.busy,
                onUndo = viewModel::onUndoSettle,
                onDismiss = viewModel::onDismissFeedback,
            )
        },
    ) {
        InnerSettleUpScreen(
            accountName = accountName,
            balance = state.ownBalance,
            repayments = state.ownRepayments,
            loading = state.loading,
            error = state.displayError,
            onSettle = viewModel::onSettle,
            onOpen = onOpen,
            onRemind = { repayment ->
                scope.launch {
                    share(
                        reminderShareText(
                            name = repayment.counterpartyName.orEmpty(),
                            amount = repayment.amount,
                            accountName = accountName,
                            ownHandles = state.ownPaymentHandles,
                        ),
                    )
                }
            },
            onRetry = viewModel::onRefresh,
            onDismiss = viewModel::onDismissError,
        )
    }
}

@Composable
private fun InnerSettleUpScreen(
    accountName: String,
    balance: BalanceSummaryUi,
    repayments: ImmutableList<SuggestedRepaymentUi>,
    loading: Boolean,
    error: TextResource?,
    onSettle: (suggestion: SuggestedSettlementDomain) -> Unit,
    onOpen: (suggestion: SuggestedSettlementDomain) -> Unit,
    onRemind: (repayment: SuggestedRepaymentUi) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("settle_up_content"),
        contentPadding = rootContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        error?.let { message ->
            item {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    onDismiss = onDismiss,
                    retryText = stringResource(Res.string.balance_retry),
                )
            }
        }
        when {
            loading -> item { LoadingCard() }
            repayments.isEmpty() && error == null ->
                item {
                    DrawnEmptyState(
                        modifier = Modifier.testTag("settle_up_done"),
                        drawing = LoomDrawing.PIGGY,
                        tone = LoomTone.MINT,
                        title = stringResource(Res.string.settle_done_title),
                        description = stringResource(Res.string.settle_done_own_message),
                    )
                }
            repayments.isNotEmpty() -> {
                item { SettleUpHero(balance = balance) }
                items(
                    repayments,
                    key = { "${it.settlement.from}-${it.settlement.to}" },
                ) { repayment ->
                    SettlementSuggestionCard(
                        repayment = repayment,
                        title = repayment.counterpartyName
                            ?: stringResource(Res.string.former_member),
                        detail = stringResource(Res.string.settle_for_account, accountName),
                        prominent = true,
                        onSettle = { onSettle(repayment.settlement) },
                        onOpen = { onOpen(repayment.settlement) },
                        secondaryAction = if (repayment.isCurrentUserSender) {
                            SettlementAction(
                                label = stringResource(Res.string.settle_pay),
                                onClick = { onOpen(repayment.settlement) },
                            )
                        } else {
                            SettlementAction(
                                label = stringResource(Res.string.settle_remind),
                                onClick = { onRemind(repayment) },
                            )
                        },
                    )
                }
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = LoomSpacing.content),
                        text = stringResource(Res.string.settle_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettleUpHero(balance: BalanceSummaryUi) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(LoomTone.MINT).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OwnBalance(modifier = Modifier.weight(1f), balance = balance)
            Drawing(modifier = Modifier.width(PiggyWidth), drawing = LoomDrawing.PIGGY)
        }
    }
}
