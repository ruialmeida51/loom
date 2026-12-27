package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ChoiceRow
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseGuestDomain
import com.eyther.lumbridge.features.expenses.domain.model.isGuest
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.account_currency
import com.eyther.lumbridge.features.expenses.generated.resources.account_name
import com.eyther.lumbridge.features.expenses.generated.resources.account_participants
import com.eyther.lumbridge.features.expenses.generated.resources.account_save
import com.eyther.lumbridge.features.expenses.generated.resources.already_saved
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.presentation.components.AccountGuestsSection
import com.eyther.lumbridge.features.expenses.presentation.components.AccountIconPicker
import com.eyther.lumbridge.features.expenses.presentation.components.GuestTag
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdCurrencyDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.MemberTickRow
import org.jetbrains.compose.resources.stringResource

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
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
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
                GroupedSurface {
                    ChoiceRow(
                        title = stringResource(Res.string.account_currency),
                        tag = "account_currency",
                        choices = HouseholdCurrencyDomain.supportedCodes.toList(),
                        selected = currency,
                        label = { code -> code },
                        glyph = Glyph.MONEY,
                        enabled = !editing && !busy,
                        onSelected = onCurrency,
                    )
                }
                TitledGroup(
                    modifier = Modifier.padding(top = LoomSpacing.small),
                    title = stringResource(Res.string.account_participants),
                ) {
                    GroupedSurface {
                        members.forEachIndexed { index, member ->
                            key(member.id) {
                                if (index > 0) LoomDivider()
                                MemberTickRow(
                                    modifier = Modifier.testTag("split_person_${member.name}"),
                                    member = member,
                                    checked = member.id in selected,
                                    // Whoever makes the account is always in it.
                                    enabled = !editing && !busy && member.id != userId,
                                    onToggle = { onParticipant(member.id) },
                                    tag = { if (member.isGuest) GuestTag() },
                                )
                            }
                        }
                    }
                }
                if (showsGuests)
                    AccountGuestsSection(
                        modifier = Modifier.padding(top = LoomSpacing.small),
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
