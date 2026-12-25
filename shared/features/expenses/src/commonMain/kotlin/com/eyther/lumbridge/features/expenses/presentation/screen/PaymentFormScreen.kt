package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.payment_record_hint
import com.eyther.lumbridge.features.expenses.generated.resources.payment_when
import com.eyther.lumbridge.features.expenses.generated.resources.payment_who_got
import com.eyther.lumbridge.features.expenses.generated.resources.payment_who_paid
import com.eyther.lumbridge.features.expenses.presentation.components.MoneyEntryCard
import com.eyther.lumbridge.features.expenses.presentation.components.PayWithSection
import com.eyther.lumbridge.features.expenses.presentation.components.PaymentPeople
import com.eyther.lumbridge.features.expenses.presentation.components.guestQualifier
import com.eyther.lumbridge.features.expenses.presentation.components.paymentTitle
import com.eyther.lumbridge.features.expenses.presentation.mapper.saveText
import com.eyther.lumbridge.features.expenses.presentation.mapper.toPaymentPerson
import com.eyther.lumbridge.features.expenses.presentation.model.PayOptionsUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentFormScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.MemberPickerRow
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/**
 * Renders one ViewModel-owned draft; the Host owns date navigation and handles a successful Save.
 */
@Composable
fun PaymentFormScreen(
    viewModel: PaymentFormScreenViewModelContract,
    onSaved: () -> Unit,
    onAlreadySaved: (accountId: String, paymentId: String) -> Unit,
    onChooseDate: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(state.redirectTo) {
        when (val redirect = state.redirectTo) {
            PaymentFormScreenViewModelContract.RedirectTo.Saved -> {
                viewModel.onNavigationHandled()
                onSaved()
            }
            is PaymentFormScreenViewModelContract.RedirectTo.AlreadySaved -> {
                viewModel.onNavigationHandled()
                onAlreadySaved(redirect.accountId, redirect.paymentId)
            }
            null -> Unit
        }
    }
    InnerPaymentFormScreen(
        members = state.members,
        payOptions = state.payOptions,
        userId = state.userId,
        currency = state.currency,
        from = state.from,
        to = state.to,
        amount = state.amount,
        date = state.date,
        today = state.today,
        saveAmount = state.saveAmount,
        loading = state.loading,
        busy = state.busy,
        canSave = state.canSave,
        error = state.error,
        notice = state.notice,
        onFrom = viewModel::onFromChanged,
        onTo = viewModel::onToChanged,
        onAmount = viewModel::onAmountChanged,
        onDate = onChooseDate,
        onSave = viewModel::onSave,
        onRetry = viewModel::onRetry,
        onDismiss = viewModel::onDismissError,
    )
}

@Composable
private fun InnerPaymentFormScreen(
    members: ImmutableList<MemberDomain>,
    payOptions: PayOptionsUi?,
    userId: String,
    currency: String,
    from: String,
    to: String,
    amount: String,
    date: LocalDate?,
    today: LocalDate?,
    saveAmount: String?,
    loading: Boolean,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    notice: TextResource?,
    onFrom: (memberId: String) -> Unit,
    onTo: (memberId: String) -> Unit,
    onAmount: (amount: String) -> Unit,
    onDate: () -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(Modifier.fillMaxSize().imePadding().testTag("payment_form_content")) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            when {
                loading -> LoadingForm()
                members.isNotEmpty() -> {
                    MoneyEntryCard(
                        tone = LoomTone.MINT,
                        amount = amount,
                        currency = currency,
                        enabled = !busy,
                        imeAction = ImeAction.Done,
                        onAmount = onAmount,
                        amountModifier = Modifier.testTag("repayment_amount"),
                        header = {
                            val sender = members.toPaymentPerson(id = from)
                            val recipient = members.toPaymentPerson(id = to)
                            PaymentPeople(from = sender, to = recipient)
                            Text(
                                modifier = Modifier.padding(top = LoomSpacing.small),
                                text = paymentTitle(
                                    fromName = sender.name,
                                    toName = recipient.name,
                                    isUserSender = from == userId,
                                    isUserRecipient = to == userId,
                                ),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        },
                    )
                    GroupedSurface {
                        MemberPickerRow(
                            modifier = Modifier.testTag("payment_sender"),
                            label = stringResource(Res.string.payment_who_paid),
                            members = members,
                            qualifier = guestQualifier(),
                            selectedId = from,
                            currentUserId = userId,
                            onSelected = onFrom,
                            enabled = !busy,
                        )
                        LoomDivider()
                        MemberPickerRow(
                            modifier = Modifier.testTag("payment_recipient"),
                            label = stringResource(Res.string.payment_who_got),
                            members = members,
                            qualifier = guestQualifier(),
                            selectedId = to,
                            currentUserId = userId,
                            onSelected = onTo,
                            enabled = !busy,
                        )
                        LoomDivider()
                        NavigationRow(
                            modifier = Modifier.testTag("repayment_date"),
                            title = date?.let { dayText(day = it, today = today) }.orEmpty(),
                            description = stringResource(Res.string.payment_when),
                            glyph = Glyph.CALENDAR,
                            onClick = onDate,
                            enabled = !busy,
                        )
                    }
                    payOptions?.let { PayWithSection(options = it) }
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(Res.string.payment_record_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            notice?.let { DraftNotice(message = it) }
            error?.let { message ->
                ErrorNotice(
                    message = message,
                    onDismiss = if (members.isEmpty()) null else onDismiss,
                )
                if (members.isEmpty())
                    LoomSecondaryButton(
                        text = stringResource(Res.string.balance_retry),
                        onClick = onRetry,
                        enabled = !loading,
                    )
            }
        }
        LoomButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
                .testTag("record_repayment_submit"),
            text = saveText(amount = saveAmount),
            onClick = onSave,
            enabled = canSave,
            loading = busy,
        )
    }
}
