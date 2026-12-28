package com.eyther.lumbridge.app.navigation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.resources.TextResource

/**
 * Says what was just done over whichever page a Host shows next, as when a form closes.
 *
 * @param bottomPadding Room for a button in the corner of the page it shows over.
 */
@Composable
internal fun HostFeedback(
    message: TextResource?,
    onDismiss: () -> Unit,
    bottomPadding: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    Box {
        content()
        SuccessSnackbar(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottomPadding),
            message = message,
            onDismiss = onDismiss,
        )
    }
}
