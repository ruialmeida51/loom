package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseGuestDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.account_currency
import com.eyther.lumbridge.features.expenses.generated.resources.account_name
import com.eyther.lumbridge.features.expenses.generated.resources.account_participants
import com.eyther.lumbridge.features.expenses.generated.resources.account_save
import com.eyther.lumbridge.features.expenses.generated.resources.already_saved
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.presentation.components.AccountGuestsSection
import com.eyther.lumbridge.features.expenses.presentation.components.AccountIconPicker
import com.eyther.lumbridge.features.expenses.presentation.components.PersonChips
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdCurrencyDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import org.jetbrains.compose.resources.stringResource

private val CurrencyHeight = 44.dp

@Composable
fun ExpenseAccountFormScreen(
    viewModel: ExpenseAccountFormScreenViewModelContract,
    onSaved: (accountId: String) -> Unit,
    onAlreadySaved: (accountId: String) -> Unit,
    savedWhileAway: Boolean = false,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(state.redirectTo) {
        when (val redirect = state.redirectTo) {
            is ExpenseAccountFormScreenViewModelContract.RedirectTo.Saved -> {
                viewModel.onNavigationHandled()
                onSaved(redirect.accountId)
            }
            is ExpenseAccountFormScreenViewModelContract.RedirectTo.AlreadySaved -> {
                viewModel.onNavigationHandled()
                onAlreadySaved(redirect.accountId)
            }
            null -> Unit
        }
    }
    InnerExpenseAccountFormScreen(
        name = state.name,
        currency = state.currency,
        icon = state.icon,
        onIcon = viewModel::onIconChanged,
        members = state.members,
        selected = state.selected,
        guests = state.guests,
        showsGuests = state.showsGuests,
        canAddGuest = state.canAddGuest,
        guestBusyId = state.guestBusyId,
        userId = state.userId,
        editing = state.account != null,
        loading = state.loading,
        busy = state.busy,
        canSave = state.canSave,
        error = state.error,
        notice = state.notice,
        savedWhileAway = savedWhileAway,
        onName = viewModel::onNameChanged,
        onCurrency = viewModel::onCurrencyChanged,
        onParticipant = viewModel::onParticipantToggled,
        onGuestAdded = viewModel::onGuestAdded,
        onGuestRenamed = viewModel::onGuestRenamed,
        onGuestRemoved = viewModel::onGuestRemoved,
        onSave = viewModel::onSave,
        onRetry = viewModel::onRetry,
        onDismiss = viewModel::onDismissError,
    )
}

@Composable
private fun InnerExpenseAccountFormScreen(
    name: String,
    currency: String,
    icon: ExpenseAccountIconDomain,
    onIcon: (icon: ExpenseAccountIconDomain) -> Unit,
    members: List<MemberDomain>,
    selected: Set<String>,
    guests: List<ExpenseGuestDomain>,
    showsGuests: Boolean,
    canAddGuest: Boolean,
    guestBusyId: String?,
    userId: String,
    editing: Boolean,
    loading: Boolean,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    notice: TextResource?,
    savedWhileAway: Boolean,
    onName: (name: String) -> Unit,
    onCurrency: (currency: String) -> Unit,
    onParticipant: (memberId: String) -> Unit,
    onGuestAdded: (name: String) -> Unit,
    onGuestRenamed: (guestId: String, name: String) -> Unit,
    onGuestRemoved: (guestId: String) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (loading) LoadingForm()
            if (savedWhileAway)
                DraftNotice(message = TextResource.Resource(Res.string.already_saved))
            notice?.let { DraftNotice(message = it) }
            error?.let {
                RetryNotice(
                    message = it,
                    onRetry = onRetry,
                    onDismiss = onDismiss,
                    retryText = stringResource(Res.string.balance_retry),
                )
            }
            if (members.isNotEmpty()) {
                LabelledTextField(
                    modifier = Modifier.testTag("account_name"),
                    value = name,
                    onValueChange = onName,
                    enabled = !busy,
                    label = stringResource(Res.string.account_name),
                )
                AccountIconPicker(selected = icon, enabled = !busy, onSelected = onIcon)
                GroupHeading(text = stringResource(Res.string.account_currency))
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                    verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                ) {
                    HouseholdCurrencyDomain.entries.forEach { choice ->
                        PillChip(
                            modifier = Modifier.heightIn(min = CurrencyHeight),
                            text = choice.name,
                            selected = currency == choice.name,
                            role = Role.RadioButton,
                            enabled = !editing && !busy,
                            onClick = { onCurrency(choice.name) },
                        )
                    }
                }
                GroupHeading(text = stringResource(Res.string.account_participants))
                PersonChips(
                    members = members,
                    selected = selected,
                    // Whoever makes the account is always in it.
                    enabled = { member -> !editing && !busy && member.id != userId },
                    onToggle = onParticipant,
                )
                if (showsGuests)
                    AccountGuestsSection(
                        guests = guests,
                        canAdd = canAddGuest,
                        busyId = guestBusyId,
                        enabled = !busy,
                        onAdd = onGuestAdded,
                        onRename = onGuestRenamed,
                        onRemove = onGuestRemoved,
                    )
            }
        }
        LoomButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
                .testTag("save_expense_account"),
            text = stringResource(Res.string.account_save),
            onClick = onSave,
            enabled = canSave,
            loading = busy,
        )
    }
}
