package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.AddRow
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.MenuRow
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseGuestDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.account_guest_add
import com.eyther.lumbridge.features.expenses.generated.resources.account_guest_add_title
import com.eyther.lumbridge.features.expenses.generated.resources.account_guest_confirm
import com.eyther.lumbridge.features.expenses.generated.resources.account_guest_limit
import com.eyther.lumbridge.features.expenses.generated.resources.account_guest_name
import com.eyther.lumbridge.features.expenses.generated.resources.account_guest_remove
import com.eyther.lumbridge.features.expenses.generated.resources.account_guest_rename
import com.eyther.lumbridge.features.expenses.generated.resources.account_guest_rename_title
import com.eyther.lumbridge.features.expenses.generated.resources.account_guests
import com.eyther.lumbridge.features.expenses.generated.resources.ui_cancel
import org.jetbrains.compose.resources.stringResource

/** The guest being named in the dialog: a new one when [guest] is null. */
private data class GuestNaming(val guest: ExpenseGuestDomain?)

/**
 * The account form's guests: tapping one offers Rename and Remove; last comes "Add a guest". Names
 * are asked for in a short dialog; the screen decides whether a change saves at once or with the
 * form.
 */
@Composable
fun AccountGuestsSection(
    guests: List<ExpenseGuestDomain>,
    canAdd: Boolean,
    busyId: String?,
    enabled: Boolean,
    onAdd: (name: String) -> Unit,
    onRename: (guestId: String, name: String) -> Unit,
    onRemove: (guestId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var naming by remember { mutableStateOf<GuestNaming?>(null) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        GroupHeading(text = stringResource(Res.string.account_guests))
        GroupedSurface {
            guests.forEach { guest ->
                GuestRow(
                    guest = guest,
                    busy = busyId == guest.id,
                    enabled = enabled && busyId == null,
                    onRename = { naming = GuestNaming(guest) },
                    onRemove = { onRemove(guest.id) },
                )
                LoomDivider()
            }
            AddRow(
                modifier = Modifier.testTag("add_account_guest"),
                title = stringResource(Res.string.account_guest_add),
                onClick = { naming = GuestNaming(guest = null) },
                enabled = canAdd,
            )
        }
        if (guests.size >= ExpenseGuestDomain.MAXIMUM_PER_ACCOUNT)
            Text(
                stringResource(
                    Res.string.account_guest_limit,
                    ExpenseGuestDomain.MAXIMUM_PER_ACCOUNT,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
    }
    naming?.let { current ->
        GuestNameDialog(
            initial = current.guest?.name.orEmpty(),
            renaming = current.guest != null,
            onDismiss = { naming = null },
            onConfirm = { name ->
                current.guest?.let { onRename(it.id, name) } ?: onAdd(name)
                naming = null
            },
        )
    }
}

@Composable
private fun GuestRow(
    guest: ExpenseGuestDomain,
    busy: Boolean,
    enabled: Boolean,
    onRename: () -> Unit,
    onRemove: () -> Unit,
) {
    MenuRow(
        title = guest.name,
        tag = "guest_${guest.name}",
        enabled = enabled,
        leading = { MemberAvatar(memberId = guest.id, name = guest.name) },
        trailing = if (busy) {
            { ActionProgress() }
        } else {
            null
        },
    ) { onDismiss ->
        LoomMenuItem(
            text = stringResource(Res.string.account_guest_rename),
            onClick = {
                onDismiss()
                onRename()
            },
        )
        LoomMenuItem(
            text = stringResource(Res.string.account_guest_remove),
            destructive = true,
            onClick = {
                onDismiss()
                onRemove()
            },
        )
    }
}

@Composable
private fun GuestNameDialog(
    initial: String,
    renaming: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String) -> Unit,
) {
    var name by remember { mutableStateOf(initial) }
    val valid = ExpenseGuestDomain(id = "", name = name).hasValidName()
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (renaming) Res.string.account_guest_rename_title
                    else Res.string.account_guest_add_title,
                ),
            )
        },
        text = {
            LabelledTextField(
                modifier = Modifier.testTag("guest_name_field"),
                value = name,
                onValueChange = { name = it.take(ExpenseGuestDomain.MAXIMUM_NAME_LENGTH) },
                label = stringResource(Res.string.account_guest_name),
            )
        },
        confirmButton = {
            DialogActions(
                confirmText = stringResource(Res.string.account_guest_confirm),
                dismissText = stringResource(Res.string.ui_cancel),
                confirmEnabled = valid,
                confirmModifier = Modifier.testTag("confirm_guest_name"),
                onConfirm = { onConfirm(name) },
                onDismiss = onDismiss,
            )
        },
    )
}
