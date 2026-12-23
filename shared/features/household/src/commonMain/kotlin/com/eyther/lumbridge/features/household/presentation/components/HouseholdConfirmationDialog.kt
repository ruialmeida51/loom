package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.management_confirm_name
import com.eyther.lumbridge.features.household.generated.resources.ui_cancel
import com.eyther.lumbridge.features.household.presentation.model.HouseholdConfirmationContentUi
import org.jetbrains.compose.resources.stringResource

/** Confirmation content is household-owned; the Host composes financial impact from Expenses. */
@Composable
fun HouseholdConfirmationDialog(
    confirmation: HouseholdConfirmationContentUi,
    name: String,
    confirmationName: String,
    busy: Boolean,
    canConfirm: Boolean,
    error: TextResource?,
    onNameChanged: (name: String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    balanceContent: @Composable () -> Unit,
) {
    AlertDialog(
        modifier = Modifier.testTag("household_confirmation"),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(confirmation.title.getString()) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                Text(confirmation.message.getString())
                balanceContent()
                if (confirmation.requiresName)
                    LabelledTextField(
                        modifier = Modifier.testTag("household_confirmation_name"),
                        value = confirmationName,
                        onValueChange = onNameChanged,
                        label = stringResource(Res.string.management_confirm_name, name),
                        enabled = !busy,
                    )
                error?.let { ErrorNotice(message = it) }
            }
        },
        onDismissRequest = { if (!busy) onDismiss() },
        confirmButton = {
            DialogActions(
                confirmText = confirmation.action.getString(),
                dismissText = confirmation.dismiss?.getString()
                    ?: stringResource(Res.string.ui_cancel),
                onConfirm = onConfirm,
                onDismiss = onDismiss,
                destructive = confirmation.destructive,
                confirmEnabled = canConfirm,
                busy = busy,
                confirmModifier = Modifier.testTag("confirm_household_action"),
            )
        },
    )
}
