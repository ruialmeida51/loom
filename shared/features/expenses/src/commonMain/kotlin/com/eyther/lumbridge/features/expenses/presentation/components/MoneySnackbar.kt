package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.ui_undo
import org.jetbrains.compose.resources.stringResource

/** Money's feedback: plain for deletions, with Undo for a repayment recorded from its card. */
@Composable
fun MoneySnackbar(
    message: TextResource?,
    canUndo: Boolean,
    busy: Boolean,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SuccessSnackbar(
        modifier = modifier,
        message = message,
        actionText = if (canUndo) stringResource(Res.string.ui_undo) else null,
        actionEnabled = !busy,
        actionLoading = busy,
        onAction = onUndo,
        onDismiss = onDismiss,
    )
}
