package com.eyther.lumbridge.features.account.presentation.screen

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.reorder.ReorderHandle
import com.eyther.lumbridge.core.presentation.components.reorder.ReorderState
import com.eyther.lumbridge.core.presentation.components.reorder.rememberReorderState
import com.eyther.lumbridge.core.presentation.components.reorder.reorderItem
import com.eyther.lumbridge.core.presentation.components.reorder.reorderScroll
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.generated.resources.Res
import com.eyther.lumbridge.features.account.generated.resources.payment_details_help
import com.eyther.lumbridge.features.account.generated.resources.payment_details_order
import com.eyther.lumbridge.features.account.generated.resources.payment_option_favourite
import com.eyther.lumbridge.features.account.generated.resources.payment_option_new
import com.eyther.lumbridge.features.account.generated.resources.payment_options_empty_text
import com.eyther.lumbridge.features.account.generated.resources.payment_options_empty_title
import com.eyther.lumbridge.features.account.generated.resources.retry
import com.eyther.lumbridge.features.account.presentation.mapper.glyph
import com.eyther.lumbridge.features.account.presentation.mapper.label
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.PaymentOptionsScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** How housemates can pay this person back, the favourite first. */
@Composable
fun PaymentOptionsScreen(viewModel: PaymentOptionsScreenViewModelContract) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = state.feedback, onDismiss = viewModel::onFeedbackDismissed)
        },
        floatingActionButton = if (state.canAdd) {
            {
                AddFab(
                    modifier = Modifier.testTag("add_payment_option"),
                    label = stringResource(Res.string.payment_option_new),
                    onClick = viewModel::onAdd,
                )
            }
        } else {
            null
        },
    ) {
        InnerPaymentOptionsScreen(
            options = state.shown,
            loading = state.loading,
            loaded = state.options != null,
            busy = state.busy,
            loadError = state.loadError,
            orderError = state.orderError,
            onRetry = viewModel::onRefresh,
            onDismissError = viewModel::onDismissError,
            onEdit = viewModel::onEdit,
            onReorder = viewModel::onReorder,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_delete_payment_option",
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
            error = state.deleteError,
        )
    }
}

@Composable
private fun InnerPaymentOptionsScreen(
    options: ImmutableList<PaymentOptionDomain>,
    loading: Boolean,
    loaded: Boolean,
    busy: Boolean,
    loadError: TextResource?,
    orderError: TextResource?,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onEdit: (option: PaymentOptionDomain) -> Unit,
    onReorder: (ids: List<String>) -> Unit,
) {
    val reorder = rememberReorderState(
        ids = remember(options) { options.map { it.id } },
        orientation = Orientation.Vertical,
        onReorder = onReorder,
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_options_content")
            .reorderScroll(reorder)
            .padding(rootContentPadding(bottom = FloatingActionContentPadding)),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        loadError?.let { message ->
            RetryNotice(
                message = message,
                onRetry = onRetry,
                retryText = stringResource(Res.string.retry),
            )
        }
        orderError?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
        when {
            loading -> LoadingRows()
            options.isNotEmpty() -> {
                Text(
                    text = stringResource(
                        if (options.size > 1) Res.string.payment_details_order
                        else Res.string.payment_details_help,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OptionRows(options = options, reorder = reorder, busy = busy, onEdit = onEdit)
            }
            loaded ->
                DrawnEmptyState(
                    drawing = LoomDrawing.PIGGY,
                    tone = LoomTone.MINT,
                    title = stringResource(Res.string.payment_options_empty_title),
                    description = stringResource(Res.string.payment_options_empty_text),
                )
        }
    }
}

@Composable
private fun OptionRows(
    options: ImmutableList<PaymentOptionDomain>,
    reorder: ReorderState,
    busy: Boolean,
    onEdit: (option: PaymentOptionDomain) -> Unit,
) {
    GroupedSurface {
        reorder.arrange(items = options, id = { it.id }).forEachIndexed { index, option ->
            key(option.id) {
                if (index > 0) LoomDivider()
                OptionRow(
                    option = option,
                    isFavourite = index == 0 && options.size > 1,
                    reorder = if (options.size > 1) reorder else null,
                    enabled = !busy,
                    onClick = { onEdit(option) },
                )
            }
        }
    }
}

/** @param reorder Null for the only one, which has nowhere to go. */
@Composable
private fun OptionRow(
    option: PaymentOptionDomain,
    isFavourite: Boolean,
    reorder: ReorderState?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val kind = stringResource(option.kind.label())
    val title = option.name ?: kind
    Row(
        modifier = Modifier.fillMaxWidth().then(
            reorder?.let {
                Modifier.reorderItem(
                    state = it,
                    id = option.id,
                    shape = MaterialTheme.shapes.medium,
                )
            } ?: Modifier,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        reorder?.let {
            ReorderHandle(
                modifier = Modifier.testTag("reorder_payment_${option.id}"),
                state = it,
                id = option.id,
                name = title,
                enabled = enabled,
            )
        }
        NavigationRow(
            modifier = Modifier.weight(1f).testTag("payment_option_${option.id}"),
            title = title,
            description = if (option.name == null) option.formatted()
            else "$kind · ${option.formatted()}",
            glyph = option.kind.glyph(),
            value = if (isFavourite) stringResource(Res.string.payment_option_favourite) else null,
            onClick = onClick,
            enabled = enabled,
        )
    }
}
