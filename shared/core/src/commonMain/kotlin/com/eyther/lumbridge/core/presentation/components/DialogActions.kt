package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/** Equal-width actions for brief dialogs. Form sheets retain their vertically stacked footer. */
@Composable
fun DialogActions(
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmEnabled: Boolean = true,
    busy: Boolean = false,
    destructive: Boolean = false,
    confirmModifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LoomSpacing.medium, vertical = LoomSpacing.small)
            .height(IntrinsicSize.Min)
            .testTag("dialog_actions"),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        LoomSecondaryButton(
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("dialog_dismiss"),
            text = dismissText,
            onClick = onDismiss,
            enabled = !busy,
        )
        if (destructive)
            DestructiveButton(
                modifier = confirmModifier.weight(1f).fillMaxHeight(),
                text = confirmText,
                onClick = onConfirm,
                enabled = confirmEnabled,
                loading = busy,
                filled = true,
            )
        else
            LoomButton(
                modifier = confirmModifier.weight(1f).fillMaxHeight(),
                text = confirmText,
                onClick = onConfirm,
                enabled = confirmEnabled,
                loading = busy,
            )
    }
}
