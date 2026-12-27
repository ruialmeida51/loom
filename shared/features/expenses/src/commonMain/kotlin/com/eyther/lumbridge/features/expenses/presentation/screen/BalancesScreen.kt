package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarMonthText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_line_owe
import com.eyther.lumbridge.features.expenses.generated.resources.balance_line_owed
import com.eyther.lumbridge.features.expenses.generated.resources.balance_person_owes
import com.eyther.lumbridge.features.expenses.generated.resources.balance_person_owes_you
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.balance_who_pays
import com.eyther.lumbridge.features.expenses.generated.resources.balance_you_owe_person
import com.eyther.lumbridge.features.expenses.generated.resources.balance_you_settled
import com.eyther.lumbridge.features.expenses.generated.resources.everyone_title
import com.eyther.lumbridge.features.expenses.generated.resources.former_member
import com.eyther.lumbridge.features.expenses.generated.resources.money_month_spent
import com.eyther.lumbridge.features.expenses.generated.resources.settle_for_shared
import com.eyther.lumbridge.features.expenses.presentation.components.HandleBalanceShare
import com.eyther.lumbridge.features.expenses.presentation.components.MemberBalanceRow
import com.eyther.lumbridge.features.expenses.presentation.components.MoneySnackbar
import com.eyther.lumbridge.features.expenses.presentation.components.SettlementSuggestionCard
import com.eyther.lumbridge.features.expenses.presentation.mapper.accountLabel
import com.eyther.lumbridge.features.expenses.presentation.model.BalanceSummaryUi
import com.eyther.lumbridge.features.expenses.presentation.model.MemberBalanceUi
import com.eyther.lumbridge.features.expenses.presentation.model.MonthSpendingUi
import com.eyther.lumbridge.features.expenses.presentation.model.SuggestedRepaymentUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** Where everyone in the chosen account stands, and who would pay whom to be even. */
@Composable
fun BalancesScreen(
    viewModel: BalancesHostViewModelContract,
    onOpen: (suggestion: SuggestedSettlementDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleBalanceShare(state = state, onHandled = viewModel::onShareHandled)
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
        InnerBalancesScreen(
            accountName = state.account?.let { accountLabel(it) }.orEmpty(),
            balance = state.ownBalance,
            repayments = state.suggestedRepayments,
            members = state.memberBalances,
            month = state.monthSummary,
            loading = state.loading,
            error = state.displayError,
            onSettle = viewModel::onSettle,
            onOpen = onOpen,
            onRetry = viewModel::onRefresh,
            onDismiss = viewModel::onDismissError,
        )
    }
}

@Composable
private fun InnerBalancesScreen(
    accountName: String,
    balance: BalanceSummaryUi,
    repayments: ImmutableList<SuggestedRepaymentUi>,
    members: ImmutableList<MemberBalanceUi>,
    month: MonthSpendingUi?,
    loading: Boolean,
    error: TextResource?,
    onSettle: (suggestion: SuggestedSettlementDomain) -> Unit,
    onOpen: (suggestion: SuggestedSettlementDomain) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("balances_content"),
        contentPadding = rootContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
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
        if (loading) item { LoadingCard() }
        else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall)) {
                    Text(
                        text = accountName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        modifier = Modifier.testTag("own_balance"),
                        text = when {
                            balance.isSettled -> stringResource(Res.string.balance_you_settled)
                            balance.isOwed ->
                                stringResource(Res.string.balance_line_owed, balance.amount)
                            else -> stringResource(Res.string.balance_line_owe, balance.amount)
                        },
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    month?.let {
                        Text(
                            modifier = Modifier.testTag("month_spending"),
                            text = stringResource(
                                Res.string.money_month_spent,
                                it.total,
                                calendarMonthText(it.month),
                                it.ownShare,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (repayments.isNotEmpty())
                item(key = "who_pays") {
                    TitledGroup(
                        modifier = Modifier.padding(top = LoomSpacing.small),
                        title = stringResource(Res.string.balance_who_pays),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.content)) {
                            repayments.forEach { repayment ->
                                SettlementSuggestionCard(
                                    repayment = repayment,
                                    title = repaymentTitle(repayment),
                                    detail = stringResource(Res.string.settle_for_shared),
                                    prominent = false,
                                    onSettle = { onSettle(repayment.settlement) },
                                    onOpen = { onOpen(repayment.settlement) },
                                )
                            }
                        }
                    }
                }
            item(key = "everyone") {
                TitledGroup(
                    modifier = Modifier.padding(top = LoomSpacing.small),
                    title = stringResource(Res.string.everyone_title),
                ) {
                    GroupedSurface {
                        members.forEachIndexed { index, member ->
                            if (index > 0) LoomDivider()
                            MemberBalanceRow(member = member)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun repaymentTitle(repayment: SuggestedRepaymentUi): String {
    val former = stringResource(Res.string.former_member)
    val from = repayment.fromName ?: former
    val to = repayment.toName ?: former
    return when {
        repayment.isCurrentUserSender -> stringResource(Res.string.balance_you_owe_person, to)
        repayment.isCurrentUserRecipient ->
            stringResource(Res.string.balance_person_owes_you, from)
        else -> stringResource(Res.string.balance_person_owes, from, to)
    }
}
