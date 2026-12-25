package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.account_everyday
import com.eyther.lumbridge.features.expenses.generated.resources.already_saved
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.detail_account
import com.eyther.lumbridge.features.expenses.generated.resources.former_member
import com.eyther.lumbridge.features.expenses.generated.resources.payment_when
import com.eyther.lumbridge.features.expenses.generated.resources.payment_who_got
import com.eyther.lumbridge.features.expenses.generated.resources.payment_who_paid
import com.eyther.lumbridge.features.expenses.presentation.components.DetailRow
import com.eyther.lumbridge.features.expenses.presentation.components.PaymentDetailsLoading
import com.eyther.lumbridge.features.expenses.presentation.components.PaymentDetailsSummaryCard
import com.eyther.lumbridge.features.expenses.presentation.model.PaymentDetailsUi
import com.eyther.lumbridge.features.expenses.presentation.model.PaymentPersonUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentDetailsScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

/** Renders a scoped payment and its confirmation; the Host owns editing and return navigation. */
@Composable
fun PaymentDetailsScreen(
    viewModel: PaymentDetailsScreenViewModelContract,
    onDeleted: () -> Unit,
    savedWhileAway: Boolean = false,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(state.redirectTo) {
        when (state.redirectTo) {
            PaymentDetailsScreenViewModelContract.RedirectTo.Deleted -> {
                viewModel.onNavigationHandled()
                onDeleted()
            }
            null -> Unit
        }
    }
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
    ) {
        InnerPaymentDetailsScreen(
            details = state.details,
            loading = state.loading,
            savedWhileAway = savedWhileAway,
            error = state.error,
            onRetry = viewModel::onRefresh,
            onDismiss = viewModel::onDismissError,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            error = state.deleteError,
            confirmationTag = "confirm_delete_payment_details",
            onConfirm = viewModel::onDeleteConfirmed,
            onDismiss = viewModel::onDeleteCancelled,
        )
    }
}

@Composable
private fun InnerPaymentDetailsScreen(
    details: PaymentDetailsUi?,
    loading: Boolean,
    savedWhileAway: Boolean,
    error: TextResource?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("payment_details_content"),
        contentPadding = PaddingValues(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        if (savedWhileAway)
            item(key = "saved_while_away") {
                DraftNotice(message = TextResource.Resource(Res.string.already_saved))
            }
        error?.let { message ->
            item(key = "error") {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    onDismiss = onDismiss,
                    retryText = stringResource(Res.string.balance_retry),
                )
            }
        }
        if (loading) item(key = "loading") { PaymentDetailsLoading() }
        else
            details?.let { payment ->
                item(key = "summary") { PaymentDetailsSummaryCard(details = payment) }
                item(key = "context") {
                    GroupedSurface {
                        DetailRow(
                            title = payment.from.name ?: stringResource(Res.string.former_member),
                            description = stringResource(Res.string.payment_who_paid),
                            leading = { PersonMark(person = payment.from) },
                        )
                        LoomDivider()
                        DetailRow(
                            title = payment.to.name ?: stringResource(Res.string.former_member),
                            description = stringResource(Res.string.payment_who_got),
                            leading = { PersonMark(person = payment.to) },
                        )
                        LoomDivider()
                        DetailRow(
                            title = calendarDateText(payment.occurredOn),
                            description = stringResource(Res.string.payment_when),
                            leading = { IconTile(glyph = Glyph.CALENDAR) },
                        )
                        LoomDivider()
                        DetailRow(
                            title = if (payment.isEveryday) {
                                stringResource(Res.string.account_everyday)
                            } else {
                                payment.accountName
                            },
                            description = stringResource(Res.string.detail_account),
                            leading = { IconTile(glyph = payment.accountGlyph) },
                        )
                    }
                }
            }
    }
}

@Composable
private fun PersonMark(person: PaymentPersonUi) {
    MemberAvatar(
        memberId = person.id,
        name = person.name.orEmpty(),
        picturePath = person.avatarPath,
    )
}
