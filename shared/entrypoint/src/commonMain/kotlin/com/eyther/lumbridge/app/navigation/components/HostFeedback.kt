package com.eyther.lumbridge.app.navigation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.resources.TextResource

/** Says what was just done over whichever page a Host shows next, as when a form closes. */
@Composable
internal fun HostFeedback(
    message: TextResource?,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box {
        content()
        SuccessSnackbar(
            modifier = Modifier.align(Alignment.BottomCenter),
            message = message,
            onDismiss = onDismiss,
        )
    }
}
