package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.form_receipt
import com.eyther.lumbridge.features.expenses.generated.resources.form_repeat
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_camera
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_gallery
import org.jetbrains.compose.resources.stringResource

private val ExtraHeight = 44.dp

/** What most expenses leave alone, one tap away: the day, repeating, and a receipt photo. */
@Composable
internal fun ExpenseExtrasRow(
    day: String,
    recurring: Boolean,
    canRepeat: Boolean,
    showsReceipt: Boolean,
    receiptEnabled: Boolean,
    cameraSupported: Boolean,
    enabled: Boolean,
    onDay: () -> Unit,
    onRecurring: (enabled: Boolean) -> Unit,
    onGallery: () -> Unit,
    onCamera: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        PillChip(
            modifier = Modifier.heightIn(min = ExtraHeight).testTag("expense_date"),
            text = day,
            selected = false,
            leadingGlyph = Glyph.CALENDAR,
            glyphTint = MaterialTheme.colorScheme.primary,
            role = Role.Button,
            enabled = enabled,
            onClick = onDay,
        )
        if (canRepeat)
            PillChip(
                modifier = Modifier.heightIn(min = ExtraHeight).testTag("expense_recurring"),
                text = stringResource(Res.string.form_repeat),
                selected = recurring,
                leadingGlyph = Glyph.REPEAT,
                glyphTint = if (recurring) null else MaterialTheme.colorScheme.primary,
                role = Role.Checkbox,
                enabled = enabled,
                onClick = { onRecurring(!recurring) },
            )
        if (showsReceipt)
            ReceiptPill(
                enabled = enabled && receiptEnabled,
                cameraSupported = cameraSupported,
                onGallery = onGallery,
                onCamera = onCamera,
            )
    }
}

@Composable
private fun ReceiptPill(
    enabled: Boolean,
    cameraSupported: Boolean,
    onGallery: () -> Unit,
    onCamera: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        PillChip(
            modifier = Modifier.heightIn(min = ExtraHeight).testTag("expense_receipt"),
            text = stringResource(Res.string.form_receipt),
            selected = false,
            leadingGlyph = Glyph.CAMERA,
            glyphTint = MaterialTheme.colorScheme.primary,
            role = Role.Button,
            enabled = enabled,
            onClick = { if (cameraSupported) expanded = true else onGallery() },
        )
        LoomMenu(expanded = expanded, onDismiss = { expanded = false }) {
            LoomMenuItem(
                text = stringResource(Res.string.receipt_camera),
                onClick = {
                    expanded = false
                    onCamera()
                },
            )
            LoomMenuItem(
                text = stringResource(Res.string.receipt_gallery),
                onClick = {
                    expanded = false
                    onGallery()
                },
            )
        }
    }
}
